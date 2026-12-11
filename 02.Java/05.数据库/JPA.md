# JPA 与 Spring Data JPA

> 来源：12.FullStack/2.SpringBoot/4.JPA的用法/1.JPA导学.md、2.数据库配置,开发环境配置文件.md、3.数据表的设计.md、4.使用JPA语法替代sql.md（合并，2026-12-11）

**本篇范围**：JPA 是什么（与 ORM、与 MyBatis 的关系）→ 接进 Spring Boot（依赖 / 数据源 / `ddl-auto` / 多环境）→ 实体映射（注解、一对一 / 一对多 / 多对多、懒加载、物理外键）→ 用方法名和导航属性替代 SQL → 表设计约定 → 适用范围；末尾是与 MyBatis 的对照表。

MyBatis 的做法（Mapper 代理、resultMap、动态 SQL、分页插件）**不在本篇复述**，见 `02.Java/04.框架/MyBatis/01.MyBatis核心.md`、`02.Mapper与动态SQL.md`、`03.批量与增删改.md`。

---

## 一、是什么

### 1. JPA 与 ORM

- Jakarta Persistence（JPA）：关系型数据库的查询机制，**可能更适合做简单查询**，可以操作数据库对象
- 有说法「JPA 不如 MyBatis」，但 JPA 可能用起来更方便；**很多项目要求两者都要会**
- ORM（对象关系映射）：简单说就是 `用实体类操作数据库`
    - 用实体来表达数据库的数据
    - **创建表只是 ORM 的一个附属功能**
- 原文反复强调的一句：**JPA 重要的不是创建表格，而是实体与实体之间的关系配置**

### 2. 在分层里的位置

- `Controller → Service → Repository`：Service 写复杂的业务逻辑，Repository 继承 `JpaRepository` 完成数据访问
- 导学部分花了大篇幅讲 Controller 与 Service 之间用接口还是实现类，**这部分是通用分层 / OCP 讨论，与 JPA 本身无关**，压缩保留在 §一.3

### 3. 附：分层与依赖倒置（原文导学，与 JPA 无直接关系）

1. 分层的目的
    1. 在微服务之前，分层是为了各个团队互不影响，是一种**水平分割**
    2. 微服务是**垂直分割**
    3. 最终目的还是 OCP（对扩展开放、对修改关闭）
        - 例：中台
2. Controller 调 Service 时直接用类吗？
    1. 层与层之间应该用 `接口` 实现松耦合
        - 原因：引用具体的类，一旦要改这个类，也会引起 Controller 的变化；依赖接口则 `BannerController` 不需要修改
    2. 如果确定这个 Banner 不怎么修改，也可以直接依赖实现类
        - 每多一个方法，两个地方都要加，可能造成繁琐
        - 但规范上还是应该加上
        - 为了让接口发挥作用，尽可能把代码的 `粒度` 做小，让每个类承担的职责尽量少
            - OCP 本身就要求用**替换**代替**修改**
            - 降低替换一个类的难度
    3. 接口 → 策略模式
        - 比如计算金额，浮点数计算时需要用到 `策略模式`，这个时候`必须使用接口`
        - 策略模式：把**需要变化的代码**独立出来
            - 有的鸭子会飞，有的鸭子不会飞：`FlyBehavior` 接口，`FlyWithWing` / `FlyNoWay` 两个实现
            ```java
            class Duck {
                FlyBehavior flyBehavior;   // 面向接口
                void fly() {
                    flyBehavior.fly();
                }
            }
            // 新建子类时指定 FlyBehavior 的具体实现（会不会飞）
            // 这样即使到了运行时，也可以动态改变
            ```
            - 会飞、不会飞、飞得快、飞得慢都是一个个策略
                - 好处是把算法从对象类中分离出来
        - 其他例子：地图软件里走路、坐公交、打车费用不同；全塞进一个类会有很多 if-else，而且类非常大，分开后代码简洁很多
        - 常用：调用 API 失败时的 `RetryStrategy`——隔 1 秒重试；1 秒、2 秒、4 秒的指数重试
3. 结构
    - `Service` 包
        - `Banner` 接口（方法签名）
        - `BannerImpl` 实现类，`@Service`

---

## 二、接进 Spring Boot

### 1. 数据表从哪来

1. 数据表如何创建、如何查询，是原文开篇的两个问题
2. 建表三种方式
    1. 可视化工具（Navicat、MySQL Workbench）
    2. 手写 SQL 语句
    3. 使用 Model 模型类生成表（Entity → 数据表），**这是 JPA 提供的功能**
        - 写一个 class，加上 JPA 的注解，然后映射到数据库
3. **要不要用实体生成表，要看项目复杂度决定**；涉及物理外键时原文的结论是「还是不要用实体生成数据表了，不好用」（见 §三.8）

### 2. 建库

- 字符集：`utf8mb4`
- 排序规则：`utf8mb4_general_ci`（按中文排序）

### 3. 依赖

- `spring-boot-starter-data-jpa`：没有它 `@Entity` 在 IDE 里没有自动补全
- 还需要 JDBC 与 MySQL 驱动依赖
- 注意包名：原文写的是 `javax.persistence.*`，**别引用错了**（Boot 3 起改为 `jakarta.persistence.*`，见「待复核」）

### 4. 数据源配置

1. 用配置文件建立代码到数据库的连接，**不要用 `application.properties`**
    - `.properties` 是比较老的格式，建议用 `yml`；直接新建一个 `application.yml`，旧的不用管
2. 配置 MySQL 连接

```yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sleeve?characterEncoding=utf-8&serverTimezone=GMT%2B9
    username: root
    password: 970601
```

> 修正：原文的 `url / username / password` 与 `datasource` 写在同一缩进层级，YAML 里这样不会被识别成数据源属性；已按 YAML 语法缩进到 `datasource` 下，值未改。
>
> 提示：`serverTimezone=GMT%2B9` 里的 `%2B` 是 `+` 的 URL 编码，即 `GMT+9`（日本时区，与课程项目一致）；国内项目应改成 `+8`。

### 5. JPA 配置与 `ddl-auto`

只配 JDBC 连接不行，还需要 JPA 的配置：

```yml
spring:
  profiles:
    active: dev
  jpa:
    hibernate:
      ddl-auto: update
```

- `update`：每次启动保留已做成的表
    - 但如果不把数据表删除，很难把新的字段加进去
- `create-drop`：每次启动环境删除旧表，重新做成新表
- 配置好后启动，数据库那边就会自动生成 `banner` 表
- 创建表只是 ORM 的附属功能，`@Column` / `@Transient` 这类字段级注解见 §三.1

> 修正：原文代码块里 `profiles / jpa` 均未缩进到 `spring` 下，已按 YAML 重排。

### 6. 多环境配置文件

1. 根据环境动态选择配置文件（开发环境、生产环境）
    - `resources`（只要在这个目录下面，里面结构无所谓，**主要是文件名不能错**）
        - `application.yml`
        - `config/`
            - `application-dev.yml`
            - `application-prod.yml`

```yml
# application.yml：选择具体配置文件
spring:
  profiles:
    active: dev

# application-dev.yml：能自动找到这个
server:
  port: 8081
```

> 修正：原文注释里的 `applcation.yml` 缺 `i`，已改为 `application.yml`。

2. 如何在不同的环境启动 app？
    1. 在开发环境用 IDE 启动
        - 能不能不修改配置文件就切换环境？可以，通常用命令启动 Spring Boot 程序
    2. 打包
        - 开发完成后编译获得一个 jar 包
            - Maven 窗口 → lifecycle → `install` → run maven build
            - 或者用命令行：`mvn clean package`
                - 输出在 `target` 里，如 `missyou-0.0.1-SNAPSHOT.jar`
                - 称为 uber jar（`超级 JAR 包`），因为内置了 Tomcat 服务器，可以直接运行
                    - 老的 `war` 包则需要结合 Tomcat 服务器一同使用
    3. 用 java 运行这个 jar 包，并**指定**运行环境
        - `java -jar xxx.jar --spring.profiles.active=dev`

> 修正：原文「开完完成后」「制定运行环境」为笔误，已改为「开发完成后」「指定运行环境」。

---

## 三、实体映射

### 1. 常用注解

| 注解 | 作用 |
|---|---|
| `@Entity` | 类 → 表；配上注解后由 JPA 生成表 |
| `@Id` | 主键 |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | 自增长（原文「自增涨」为笔误） |
| `@Column(length = 10)` | 限制字段长度 |
| `@Transient` | 该属性仅在 Class 里用，**不映射**到数据库表 |

- 用 `@Entity` 自动生成、不加限制时：`String` 类型都是 255，`long` 是 20
- 所以要结合 `@Column(length = 10)` 收窄

### 2. 单向一对多

`banner` 是一，`bannerItem` 是多，只在 `Banner` 一侧放导航属性：

```java
@Entity
public class Banner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 自增长
    private long id;

    @OneToMany                       // 1. 声明一对多的关系
    @JoinColumn(name = "bannerId")   // 2. 指定外键
    private List<BannerItem> items;  // 这个属性叫「导航属性」
}

@Entity
public class BannerItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private long bannerId; // 外键
}
```

- 导航属性的作用：只查 `Banner`，就能通过它拿到这一组 `BannerItem`（等于替代了手写 join）
- `@JoinColumn` 必须指定：不指定的话 JPA 不知道如何维护两张表的关系（原文存疑：会生成一张多对多的第三张表，见「待复核」）
- 也可以在 `BannerItem` 里再定义 `List<Banner>`，实现另一个方向的单向一对多
- 注意：**这种方式生成的是物理外键**（见 §三.8）

### 3. 懒加载 / 急加载

1. 默认是需要用 `BannerItem` 时才会查询 `BannerItem`——也就是**默认懒加载**，节约一次 SQL 查询
2. 怎么验证确实查了库？
    - 在数据库里加数据
    - 让控制台直接显示 SQL 语句

```yml
spring:
  jpa:
    properties:
      hibernate:
        show_sql: true
        format_sql: true
```

3. 有时要 `BannerItem`，有时只要 `Banner` 的数据
    - JPA 默认就是懒加载，可以改成急加载，但**不建议**
    - `@OneToMany(fetch = FetchType.EAGER)`

### 4. 双向一对多（用得不多，了解即可）

1. 用途：有时业务需要单独查 `BannerItem`，同时想知道它对应的 `Banner`，此时两个类都要有导航属性
2. 三条要点
    1. 双方都要有导航属性
    2. `@JoinColumn` 要设置在**关系维护端**
        - 双向关系下会生成外键，因此 `@JoinColumn` 可以不加
        - 但它还有别的作用：entity 除了创建表，还有表示数据结构的功能，此时就需要 `@JoinColumn` 了
    3. 一方的 `@OneToMany`（关系被维护端）需要再加上 `mappedBy = 多方的导航属性`
    4. 关系维护端的 `bannerId` 字段要注释掉（双向时自动生成，单向时保留）
3. 关系判定：`Banner` 是一方，`BannerItem` 是多方；**多方是关系维护端，一方是关系被维护端**

```java
/* Banner：关系的被维护端需要 mappedBy = 对方的导航属性名 */
@OneToMany(mappedBy = "banner")   // 1. 参数是 BannerItem 里导航属性的名字
// @JoinColumn(name = "bannerId") // 这个打在关系维护方（多端）
private List<BannerItem> items;

/* BannerItem：关联的外键打在关系维护端 */
@ManyToOne
@JoinColumn(name = "bannerId")    // 2. 应该打在关系维护端这边
private Banner banner;            // 1. 导航属性
// 3. 双向关系时 bannerId 会自动生成，注释掉；单向时保留
// private long bannerId;
```

> 修正：原文此处要点编号是 1、2、4、3，已重排为 1、2、3、4；`mappedby` 已改为 `mappedBy`。

### 5. 多对多（theme / spu）

1. 多对多可以看作 `两个一对多`：theme → 第三张表、spu → 第三张表
2. `两张表往往无法表示多对多的关系`，至少需要三张表
    - theme 表、spu 表、theme_spu 表
    - 第三张表至少需要三个属性：id、themeId、spuId，这样才能表示多对多
3. 单向多对多配置（再次提醒 JPA 会生成物理外键）

```java
/* Theme：作为主控方 */
@Id
private Long id;

@ManyToMany
@JoinTable( // 主要用于修改默认规则，规范第三张表的命名
    name = "theme_spu",                                   // 第三张表表名
    joinColumns = @JoinColumn(name = "theme_id"),
    inverseJoinColumns = @JoinColumn(name = "spu_id"))
private List<Spu> spuList;

/* Spu：单向多对多不用写 @ManyToMany */
@Id
private Long id;
// @ManyToMany
// private List<Theme> themeList;
```

- 为什么是 `joinColumns`（复数）？可能有多外键、联合主键的情况，但用得不多，不推荐
- 要不要给第三张表建 model？取决于这张表是否有业务上的需求

4. 双向多对多（可以先设单向，有需要再改双向）
    - 既需要在 theme 中读 spu，又需要从 spu 中读 theme
    - 需要在`关系被维护端（一端）`上加 `mappedBy`

```java
/* Spu：关系被维护端总有 mappedBy */
@ManyToMany(mappedBy = "spuList") // 双向多对多需要写这个
private List<Theme> themeList;
```

- 多对多的数据维护关系可以颠倒（主控方可以反过来）

> 修正：原文「单项多对多」应为「单向多对多」，「JoinColum」应为 `@JoinColumn`，「joinColumns 为什么是复数」一节的编号跳号，已重排。

### 6. 第三张表有没有业务意义

1. 一般的第三张表仅仅表示两个表的关系
2. 也有除了关系、本身`有业务意义的第三张表`，如 `user_coupon`
    - 这个优惠券`用户有没有使用过`？这个 `status` 状态应该记录在第三张表里
    - 这个优惠券被使用的订单 ID（`orderId`）、使用时间

### 7. 关系维护端 vs 被维护端有什么用

- 查询时没有影响，都一样
- 对**更新和删除**操作有意义，但**不推荐使用 JPA 做更新删除操作**
    1. 牵扯「孤儿 / 去孤儿」（`orphanRemoval`）
    2. 牵扯级联操作（cascade）
    3. 不过现在一般不会物理删除一条数据，不用担心

### 8. 禁止 JPA 生成物理外键

1. 结论：还是不要用实体生成数据表了，不好用
2. 方式一：在 `Banner` 上用一个**已被弃用**的注解

```java
@OneToMany(mappedBy = "banner")  // 默认是懒加载
// @JoinColumn(name = "bannerId")
@org.hibernate.annotations.ForeignKey(name = "null") // 已废弃，见「待复核」
private List<BannerItem> items;
```

3. 方式二：在 `BannerItem` 上关掉约束

```java
@ManyToOne
@JoinColumn(name = "bannerId",
            foreignKey = @ForeignKey(value = ConstraintMode.NO_CONSTRAINT))
private Banner banner;
```

4. 方式三：通过重写 JPA 对 MySQL 的方言（dialect）来实现不生成外键

> 修正：原文「五里外键」为笔误，应为「物理外键」。

---

## 四、JPQL 与原生 SQL

> **本节口径**：四篇输入只讲到「用 JPA 语法替代 SQL」= Repository 的**方法名派生查询** + **导航属性替代 join**。JPQL 语句本身（`@Query`、`:param`、`nativeQuery = true`）四篇里都没有写，不在本篇补，缺口列在末尾。

### 1. Repository：方法名即 SQL

- 建一个新包 `repository`，用于衔接 repository 和 service
- 定义一个 interface，**继承 `JpaRepository<实体, 主键类型>`**
- 只要定义的**方法名符合格式**，就不需要写实现，JPA 自动生成 SQL

```java
public interface BannerRepository extends JpaRepository<Banner, Long> {
    // 只要定义一个方法签名就行
    Banner findOneById(Long i);
    Banner findOneByName(String name);
}
// 然后在 ServiceImpl 里注入调用
```

### 2. 导航属性替代 join

- ORM 允许不写 SQL 语句完成查询
- 用导航属性替代 join：拿 `Banner` 时通过 `items` 直接取到对应的 `BannerItem`，不手写 join
- 单表查询 vs 连表查询（原文口径）
    - 如果都用单表查询：数据库执行效率高，但是 Java 开发的效率低
    - 原文由此得出的结论不是「JPA 帮你写复杂 SQL」，而是：**JPA 重要的不是建表，而是实体与实体之间的关系配置**；它更适合简单查询

### 3. 与原生 SQL 的关系

- 原生 SQL、`@Query` 写法本篇未覆盖（见缺口 1）
- 课程另一篇 `12.FullStack/2.SpringBoot/10.优惠券/3.SQL与JPQL.md` 有 JPQL 与原生 SQL 的写法对照（`nativeQuery`、`join 导航属性`、`:cid` 参数），**不在本次合并范围**，需要时单独去查

---

## 五、表设计约定

### 1. 先问三个关系

每次设计一张表，分析这张表与其它表的**三个关系**是最重要的：

1. `一对一`：一个人只有一个身份证号码
    - 一般是数据太多时才拆成两个表
    - 什么时候需要一对一？
        - 一个表的数据过多（比如 100 个以上字段），考虑`查询效率`，建议拆成 5 个表以上
        - 从业务角度，希望不同的业务归类在不同表里
2. `一对多`：一个班级有多个学生
    - **最常见的关系**
    - 有单向一对多、单向多对多等写法
3. `多对多`：老师和学生，一个老师教多个学生，一个学生也有多个老师
    - 至少需要三张表（见 §三.5）

> 修正：原文「单向一堆多」为笔误，应为「单向一对多」。

### 2. 物理外键 vs 逻辑外键

1. `物理外键`：用 `foreign key` 关联另一张表的字段
    - 影响性能，现在基本上不使用
    - 好处是强约束、保持数据一致性，但可能效率较差
    - 例：想删 banner，就必须先把 bannerItem 同 id 的删掉，或者在逻辑中对外键 id 做校验
2. `逻辑外键`：不使用 foreign key，用语法/业务逻辑产生关联
    - 对于 Web 项目，变化很多，**不推荐使用物理外键**（在表的「外键」页签下能看到）

### 3. 设计与优化的三步

1. 第一步：把表想象成一个`实体对象`来看待，而不是一个表
    - 业务 → 业务对象（Coupon、Order、User）
2. 第二步：思考对象与对象之间的关系
    - 数据库是使用`外键`来建立联系的
    - 父数据表（Parent Entity）的主键会放到另一个数据表做属性，这个属性就是外键
3. 第三步：细化、优化
    1. 长度限制、小数点、唯一索引
    2. 数据库承载上限是 5000 万条，但尽量少一些
        - `建立索引`：更高效地查询
        - `水平分表`：把一个表分成多个表，每个表承担`一定范围的 id` 的数据
        - `垂直分割`：一个表字段超过 100 个，考虑分成`多个一对一的表`，从而提高查询效率
    3. 但对查询效率影响最大的是`查询方式`而不是数据表的设计
        - `like %` 模糊查询的效率很差
    4. 新技术：`利用缓存`，尽可能`减少查询数据库的次数`
        - 这是对数据库优化`最有效的方式`
        - 把查询到的数据保存在 Redis 之类的键值对内存型数据库里
        - 硬件上 CPU 也是利用一级二级三级缓存来提升效率的
        - 之后的查询优先去缓存取数据

> 修正：原文此处编号为 1、2、3、5（缺 4），已重排为 1、2、3、4；「从而高查询效率」缺字，已补为「提高」。

### 4. 唯一索引

原文只在「细化」里提了一句「唯一索引」，**没有给出 JPA 的写法**（`@Table(uniqueConstraints = ...)` / `@Column(unique = true)`），缺口见末尾。

---

## 六、适用范围（作用域）

1. **适合**
    - 简单项目、单表查询（JPA 非常适合做单表查询）
    - 需要**实体与实体之间关系配置**的场景——这是 JPA 最大的优点，也是它真正重要的地方
    - 快速把表建起来（`ddl-auto`）、快速出 CRUD（`JpaRepository` 方法名派生）
2. **不适合 / 不推荐**
    - 复杂查询与连表：要靠 JPQL / 原生 SQL，JPA 自身不会替你优化
    - 更新、删除：原文明确「不推荐使用 JPA 进行更新删除操作」（关系维护端、级联、孤儿删除都不好控）
    - 用实体生成正式表：会带出物理外键，原文结论是「不好用」
    - 数据量/表结构变化频繁时：`ddl-auto: update` 加不上新字段，要删表重建
3. **原文的定位一句话**：JPA 可能更适合做简单查询，用起来方便；但「有说法 JPA 不如 MyBatis」，很多项目要求两者都会

---

## 七、与 MyBatis 的对照（不混写）

MyBatis 的具体写法见 `02.Java/04.框架/MyBatis/`，这里只对照定位，不复述语法。

| 维度 | MyBatis | JPA |
|---|---|---|
| 定位 | **半自动** ORM，需要自己写 SQL（仓库 MyBatis 笔记原话） | **全自动** ORM，靠方法名 / 导航属性，不写 SQL |
| SQL 归属 | 自己写在 XML / 注解里，完全可控 | 由 JPA 生成，复杂查询要退回 JPQL / 原生 SQL |
| 对象与表的映射 | 配置 `对象和表`、`属性和字段` 的关系（映射文件 / resultMap） | 注解直接打在实体上（`@Entity` / `@Column`），字段同名可省略 |
| 关系处理 | 一对一 / 一对多用 `association` / `collection` 手写映射（见 `02.Mapper与动态SQL.md`） | 用 `@OneToMany` / `@ManyToOne` / `@ManyToMany` + 导航属性配置，**这是 JPA 的强项** |
| 单表简单查询 | 要写 SQL，但结果可控 | 方法名派生即可，最省事 |
| 复杂查询 / 多表 | 优势：SQL 想怎么写就怎么写 | 要吃 JPQL / 原生 SQL，优势不明显 |
| 建表 | 一般手写 DDL | `ddl-auto` 可由实体反向生成（但会带物理外键，不推荐用于正式表） |
| 学习/使用 | 上手要懂 SQL 与映射 | 上手要懂注解与关系维护端 |
| 本篇不涉及 | 缓存、插件、动态 SQL、分页（见 MyBatis 三篇） | JPQL 语法、分页（见缺口） |

**边界（工程建议，非原文结论）**：两者是**替代关系**而不是叠加关系——同一套实体上不要既写 `@Entity` 又写 MyBatis 的 resultMap 去抢映射；选一种做持久层，另一种只作为阅读别人代码的能力。原文只说了「很多项目要求两者都要会」，没有给同项目分工的结论。

> 说明：上表「定位 / SQL 归属 / 关系处理」三行的 MyBatis 侧依据来自仓库已有的 MyBatis 笔记；原文只说了「半自动 vs 全自动」「JPA 可能更适合简单查询」「很多项目两者都要会」，其余属于按现有笔记归纳，未新增技术点。

---

## 待人工复核

1. **`javax` → `jakarta`**：原文用 `javax.persistence.*`，是 Spring Boot 2.x 的包名；Boot 3.x 起全部改为 `jakarta.persistence.*`。按项目实际版本核对。
2. **`@org.hibernate.annotations.ForeignKey(name = "null")`**：该注解在 Hibernate 5.2 起已废弃，`name = "null"` 是否等价于「不生成外键」原文没有验证过程，只有「看索引，发现没有生成物理外键」一句。建议以 §三.8 方式二（`ConstraintMode.NO_CONSTRAINT`）为准，并实测确认。
3. **`@JoinColumn` 不写会不会生成第三张表**：原文自己打了个问号（「会生成一张多对多的第三张表?」），没有结论，不建议当定论背。
4. **`serverTimezone=GMT%2B9`**：日本时区；国内项目应为 `+8`（`GMT%2B8` 或 `Asia/Shanghai`）。
5. **`ddl-auto: update` 加不上新字段**：原文是经验描述（「很难把新的字段加进去」），实际行为与 Hibernate 版本有关，生产环境应显式管理 DDL。
6. **`utf8mb4_general_ci`**：原文口径；MySQL 8 默认排序规则不同，是否需要跟随版本调整需确认。

## 缺口（待补）

1. **JPQL 语法本体**：`select ... from Entity ...`、`@Query`、`:param`、`nativeQuery = true`、`@Modifying`——四篇输入里都没有（课程另一篇 `12.FullStack/2.SpringBoot/10.优惠券/3.SQL与JPQL.md` 有，未合并）。
2. **Repository 方法名派生查询的完整命名规则**：原文只给了 `findOneById` / `findOneByName`；`findBy...Containing`、`Between`、`OrderBy`、`countBy`、`existsBy`、`deleteBy` 等规则未记。
3. **分页**：`Pageable` / `Page` / `Slice` 未涉及（课程在 `12.FullStack/2.SpringBoot/5.ORM,分页/`）。
4. **唯一索引的 JPA 写法**：`@Table(uniqueConstraints = @UniqueConstraint(...))` 与 `@Column(unique = true)` 的差别、命名规则——原文只有标题。
5. **`ddl-auto` 其余取值**：`create` / `validate` / `none` 的语义，以及为什么生产禁用 `update`。
6. **禁用物理外键的 dialect 重写**：原文只有「通过重写 JPA 对 MySQL 的方言来实现」一句，没有代码。
7. **级联与孤儿删除**：`CascadeType` 各值、`orphanRemoval = true` 的实际行为——原文只提了名字。
8. **N+1 与 `fetch join`**：懒加载 + 循环取子集合的经典性能问题、`@EntityGraph`、JPQL 的 `join fetch`——四篇输入没有。
9. **事务与并发**：`@Transactional` 在 Repository/Service 上的边界、`@Version` 乐观锁——四篇输入没有（Spring 事务见 `02.Java/04.框架/Spring/01.Spring核心.md`）。
10. **`@MappedSuperclass` / 继承映射 / 审计（`@CreatedDate` 等）**：原文没有，课程其他篇有零散提及。
11. **JPA 与 MyBatis 混用的工程边界**：原文只说「很多项目要求两者都会」，没有给出同一项目里如何分工的结论；本篇 §七 的「替代而非叠加」是按两者定位归纳的口径，需按团队规范确认。
