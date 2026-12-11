# 归档说明（2026-12-10）

本目录是 2026-12-10 笔记整理第一步的产物：**只做归档，不做删除**，全部用 `git mv` 移动，保留历史，随时可 `git mv` 回来。

## 一、重复项（20 篇）

| 归档文件 | 重复对象 | 证据 |
|---|---|---|
| `02.Java/.../3.并发/bk/3.并发1.md` | `3.并发/1.线程相关.md`、`2.隐式锁，显式锁.md`、`4.ThreadLocal.md` 等 | 包含度 0.62–1.00 |
| `02.Java/.../3.并发/bk/4.并发2.md` | `3.并发/6.线程池.md`、`7.JUC 并发集合容器.md` | 包含度 0.86–1.00 |
| `02.Java/2.Java总结/4.集合框架.md` | `1.基础/2.集合.md` | 包含度 1.00（完全被包含） |
| `02.Java/2.Java总结/7.反射和代理.md` | 全文 35 字节，仅一行「去看知识星球的 1.概念.md」 | 指针文件 |
| `02.Java/.../金牌总结/1.接口总结.md` | `2.Java金牌/1.接口增强,内部类,枚举.md` | 包含度 1.00 |
| `02.Java/.../金牌总结/13.其他.md` | 同上两篇 | 包含度 1.00 |
| `04.JDBC&Servlet/4.Servlet复习/20240420/*.md`（5 篇） | `4.Servlet复习/1.HTTP协议.md`、`2.常用方法.md`、`0830 Cookie&Session.md` | 包含度 0.87–0.89 |
| `99.面试/0.项目/b.md` | `99.面试/0.项目/4.Java电商后端.md` | **正文完全相同** |
| `99.面试/bk/简历.md、简历备份.md、简历v2~v5.md`（6 篇） | `99.面试/0.简历/0.简历v6.md`（保留） | 相似度 0.48–0.89 |
| `99.面试/2.简历整改/a.md、b.md` | 同为 AI 生成的整改稿 | 含对话残留与无出处量化数字 |

## 二、空文件（10 篇，0 字节）

| 归档文件 | 说明 |
|---|---|
| `02.Java/.../金牌总结/3.并行处理.md` | 空 |
| `02.Java/.../金牌总结/4.流式编程.md` | 空 |
| `02.Java/.../金牌总结/5.NIO.md` | 空（NIO 内容在 `1.基础/5.IO流.md`） |
| `02.Java/.../金牌总结/7.范型和Collection.md` | 空 |
| `02.Java/.../金牌总结/8.Annotation.md` | 空 |
| `02.Java/.../金牌总结/9.Exception&assert.md` | 空 |
| `02.Java/.../金牌总结/11.Module&System.md` | 空 |
| `02.Java/.../3.并发/0.目录.md` | 空（导航由 `0.多线程.md` 承担） |
| `04.JDBC&Servlet/4.Servlet复习/3.JSP文件的用法.md` | 空 |
| `02.Java/3.知识星球/3.MySQL&MyBaits/4.性能优化总结.md` | 空（性能优化是空白考点，见评估报告） |

## 三、回滚方式

```bash
cd /Users/peihanggu/GithubLocal/Practice
# 单个回滚（示例）
git mv _archive/2026-12-10/02.Java/2.Java总结/4.集合框架.md 02.Java/2.Java总结/4.集合框架.md
```

> ⚠️ **不要用 `git checkout -- .` 全量回滚**：同一批工作区里还有 32 处事实修正（24 个文件）尚未提交，那条命令会把修正一起丢掉。
> 建议先在本地做两次提交，之后回滚才有安全点：
> `git add -A && git commit -m "fix: 修正笔记中的 32 处事实性错误"` → `git commit -m "chore: 归档重复与空笔记（第一步）"`

## 四、下一步（本目录不删）

1. 建 `02.Java/00.考纲地图.md`
2. 合并「集合」这一篇 → 校验扩容 1.5 / 尾插 / TreeMap null
3. 扫 `3.并发/bk/3.并发1.md` 是否含正式版没有的段落（AQS 内部结构、JMM），有则补进对应篇
4. 两周后确认无遗漏，再 `git rm` 本目录

---

## 第二批（同日）：Servlet 复习笔记并入课程笔记

| 归档文件 | 并入目标 | 合并内容 |
|---|---|---|
| `04.JDBC&Servlet/4.Servlet复习/1.HTTP协议.md` | `0828 GET&POST.md`、`0825 Servlet.md` | 请求/响应报文结构、URL 组成、HTTP 五特点、Referer/Location/refresh、Tomcat 目录、Servlet 工作流程（6/8 步）、三种实现方式 |
| `04.JDBC&Servlet/4.Servlet复习/2.常用方法.md` | `0828 GET&POST.md`、`0830 Cookie&Session.md` | req 常用 API 与乱码处理、resp 字符流/字节流与乱码、转发 vs 重定向五维对照 |
| `04.JDBC&Servlet/4.Servlet复习/4.cookie与session.md` | `0830 Cookie&Session.md` | 三大域对象对照、ServletContext 获取与用法 |

> 目标文件均为「课程版」，复习版是它们的子集；`4.Servlet复习/` 目录现在只剩 `JDBC复习/23.JDBC入门.md`（与 0824 JDBC 篇的重复尚未处理）。

---

## 第三批（同日）：JDBC 复习笔记

| 归档文件 | 并入目标 | 合并内容 |
|---|---|---|
| `04.JDBC&Servlet/4.Servlet复习/JDBC复习/23.JDBC入门.md` | `0824 JDBC.md` | JDBC 本质（接口+驱动）、八步流程、`DriverManager` 与静态块注册驱动、`executeQuery/executeUpdate`、关闭顺序、CallableStatement（IN/OUT 参数、`OracleTypes.CURSOR`）、补「为什么用 PreparedStatement（防注入）」「try-with-resources」 |

> 顺带处理：`0824` 的 Tomcat 小节改为指向 `0825 Servlet.md`，避免两处重复维护；`4.Servlet复习/` 目录已空，已删除。

## 第四批（同日）：MyBatis 复习笔记

| 归档文件 | 并入目标 | 结论 |
|---|---|---|
| `05.SSM/复习/25.MYBAITS.md` | `0906 MyBaits.md` | 逐行比对：**30 行「未覆盖」全部是注释/标题措辞差异，知识点 100% 已在目标文件中**，因此只归档、未改动目标 |

## 第五批（同日）：JavaSE 基础三篇

| 归档文件 | 并入目标 | 合并内容 |
|---|---|---|
| `02.Java/2.Java总结/1.JavaSE基础.md` | `1.基础/1.概念.md` | JDK/JRE/JVM 关系、字节码与解释+JIT、OracleJDK vs OpenJDK、向上转型与运行时多态三条件、里氏替换、封装收益 |
| `02.Java/2.Java总结/2.JavaSE基础.md` | 同上 | Object 的 11 个方法表、hashCode/equals 规则 |
| `02.Java/2.Java总结/3.JavaSE基础.md` | 同上 | 基本/包装/String 六向转换表、数组↔List、`new String("abc")` 几个对象、StringBuilder 扩容、Date/SimpleDateFormat（含线程不安全提醒） |

## 第六批（同日）：IO 框架笔记

| 归档文件 | 并入目标 | 合并内容 |
|---|---|---|
| `02.Java/2.Java总结/6.IO框架.md` | `1.基础/5.IO流.md` | IO 两个维度的分类总览（传输方式 / 操作对象）、字节缓冲流与 8KB 缓冲原理、打印流、转换流三步链、序列化（`serialVersionUID` / `transient` / 反序列化漏洞提醒）、关闭与 flush 原则 |

> 目标文件原本只有 File/字节流/字符流/缓冲字符流/NIO，缺「缓冲流的原理」「转换流」「序列化」「关闭原则」四块，已补齐。

---

## 第七批（同日）：`03.SQL/` 从「按上课日期」重组为「按主题」

原 `03.SQL/1.课程笔记/`（按天）+ `03.SQL/2.直播课/`（按场次）共 10 篇，重组为 7 个主题文件（每篇顶部有 `> 来源：…`）。
**只搬不删**：10 篇原文全部 `git mv` 到本目录，可原样搬回。

| 归档文件 | 并入目标 | 合并内容 |
|---|---|---|
| `0814_MYSQL与ORACLE的区别.md` | `06` 字段类型/引擎、`04` 常用函数差异、`01` 比较运算符与 LIKE、`02` 增删改查 | 字段类型对照、MyISAM→InnoDB、SUBSTR/NVL/CONCAT/日期函数的双边写法、`BETWEEN/IN/LIKE` 与 `INSTR/TRIM`、INSERT/UPDATE/DELETE/复制表 |
| `0815_常用关键字,子查询.md` | `01` | 笛卡尔积、内连/外连/全连、五个聚合函数与 NULL、GROUP BY 时机、SQL 执行顺序、单行/多行/多列子查询、`NOT IN` 遇 NULL、FROM 子查询 |
| `0816_两种分页,窗口函数.md` | `04` 分页与窗口、`01` 相关子查询/EXISTS/UNION | `LIMIT` 公式、`ROWID`/`ROWNUM`、三层分页、三种排名函数、相关子查询与 `EXISTS` |
| `0817_约束,索引,触发器,存储过程,事务.md` | `02` 约束/视图/触发器/存储过程/范式、`00` 索引、`03` 事务 | 六种约束、`auto_increment`、触发器 OLD/NEW、MySQL 存储过程 `IN/OUT/INOUT`、视图、三大范式、索引与优化清单、`@@autocommit`、ACID、隔离级别 |
| `0818_Oracle函数,自增,分级查询.md` | `04` Oracle 函数/分级查询、`02` SEQUENCE/GUID、`06` 差异清单 | `INITCAP/INSTR/MONTHS_BETWEEN/ADD_MONTHS/NEXT_DAY/LAST_DAY`、`TO_CHAR/TO_DATE`、`START WITH ... CONNECT BY`、序列参数与 `SYS_GUID()` |
| `0821_PL块,游标,锁,异常.md` | `05` PL/游标/异常、`03` Oracle 锁 | 匿名块、`%type`/`%rowtype`、三种循环、隐式/显式/有参游标、`SYS_REFCURSOR`、`PRAGMA exception_init`、`FOR UPDATE`/`CURRENT OF` |
| `SQL总结.md` | `01` 聚合与 CASE WHEN、`02` DROP/DELETE/TRUNCATE | `COUNT(DISTINCT)`、`MIN()` 不是「每组最小」的坑、`SUM(IF(...))`、UNION 三种用法、`CASE WHEN` 写法、次日留存率 |
| `直播课/1.SQL重要性.md` | `01` 全景/ORM、`03` ACID 与隔离级别、`00` 索引与数据量级 | SQL 历史、Redis 缓存与雪崩、四种隔离级别细节、InnoDB 加锁行为、索引分类、ORM 对比 |
| `直播课/2.SQL调优工具.md` | `00` 调优工具 | 观察工具、`EXPLAIN` 关键字、SQLAdvisor/SOAR |
| `直播课/3.JOIN语句.md` | `01` JOIN 与笛卡尔积 | JOIN 五种、SKU 规格组合、`CROSS JOIN` |

> 顺带处理：`1.课程笔记/0821_Oracle的PL` 是空目录（从未被 git 跟踪），随手删掉；`1.课程笔记/`、`2.直播课/` 在 `git mv` 后已空，一并删除。
>
> 校验：`03.SQL` 侧用脚本按「去空白 + 去列表编号 + 转小写」做子串比对 —— 10 篇原文共 **1011 行正文，未覆盖 0 行**，每篇首/中/尾抽查 3 行共 **30/30 命中**；三条既有事实修正（MySQL 8.0.16 起 CHECK 生效 / InnoDB 是 B+ 树聚簇索引 / 例题是 `min(sal)`）均在目标文件中保留。
>
> 回滚：`git mv _archive/2026-12-10/03.SQL/1.课程笔记/0815_常用关键字,子查询.md 03.SQL/` 这类单篇搬回即可（目录结构已不同，按需重建）。

---

## 第八批（同日）：Spring / MyBatis 课程版与八股版合并

| 合并目标 | 行数 | 来源 |
|---|---|---|
| `02.Java/04.框架/Spring/01.Spring核心.md` | 1185 | `0905 Spring.md`（手写 IoC）、`0915 动态代理 AOP与事务.md`、`0918` 前半、`1.Spring，AOP，异常，事务.md` |
| `02.Java/04.框架/Spring/02.SpringMVC.md` | 1152 | `0907_Maven,RequestMapping.md`、`0908 MVC原理.md`（含附一/附二）、`0918` 后半 |
| `02.Java/04.框架/Spring/03.SpringBoot.md` | 152 | `2.SpringBoot，starter.md` |
| `02.Java/04.框架/Spring/99.补充问答.md` | 20 | `Spring/补充问答.md` |
| `02.Java/04.框架/MyBatis/01.MyBatis核心.md` | 278 | `0906 MyBaits.md`、`0914`（typeAliasesPackage） |
| `02.Java/04.框架/MyBatis/02.Mapper与动态SQL.md` | 838 | `0909 Mapper专题.md`、`0909.md`、`0911 分页插件 动态SQL.md`、`0914` |
| `02.Java/04.框架/MyBatis/03.批量与增删改.md` | 258 | `0909*`、`0913 批量删除.md`、`0914` |
| `02.Java/04.框架/MyBatis/99.补充问答.md` | 39 | `MyBatis/补充问答.md` + 缺口汇总 |

- 全部源文件 `git mv` 归档，Spring 8 篇为 R100（内容零改动）
- 覆盖校验：Spring 源 1707 有效行未覆盖 3 行（全是 YAML front matter）；MyBatis 源 860 行未覆盖 5 行（元数据）
- 两版冲突处已就地标注（IoC/DI 定义、`@ControllerAdvice` 作用域等），原文均保留
- `SSM课程/` 剩余 5 篇 + `5.SSM2/`（Maven / SSM 整合手顺 / Bootstrap 上传 / Git / 0920）暂未归类

## 第九批（同日）：测试笔记合并（7 → 3 篇 + Mockito）

| 合并目标 | 行数 | 来源 |
|---|---|---|
| `02.Java/01.语言基础/测试/01.JUnit基础.md` | 92 | `1.md`（JavaUnit 版）、`1.基本用法.md`（JUnit 课程版） |
| `02.Java/01.语言基础/测试/02.注解与断言.md` | 132 | `2.注解.md`、`2.Assert.md`、`3.异常,超时,参数测试.md` |
| `02.Java/01.语言基础/测试/03.SpringBootTest与MockMVC.md` | 115 | `3.SpringBootTest.md`、`4.MockMVC测试控制层.md` |
| `02.Java/01.语言基础/测试/04.Mockito.md` | 124 | 原 `5.Mockito.md`（重编号，内容来自 11.java工作） |

- 本批是**重写式合并**（按主题重排、统一术语），不做逐行覆盖校验；已人工逐条对照原文，确保知识点无遗漏
- 关键修正：原文混用 JUnit 4（`@Before/@BeforeClass`）与 JUnit 5（`@Test`+jupiter 导入），已补「版本对照表」并标注混用不生效
- 其他笔误：`excepted`→`expected`、`assertEqeals`→`assertEquals`、`vetify`→`verify`、`MockMvcRequestBuilters`→`MockMvcRequestBuilders`、`webEnviroment`→`webEnvironment`、`this.input`→`input1`

## 第十批（同日）：12.FullStack 课程笔记中的四块通用知识

| 目标 | 行数 | 来源（`12.FullStack/2.SpringBoot/`） |
|---|---|---|
| `02.Java/04.框架/Spring/03.SpringBoot.md` | 671（原 152） | `1.理论课/` 6 篇（IoC/OCP、条件注解、自动装配原理、启动流程、Jar/War、测试与热部署） |
| `02.Java/04.框架/Spring/04.统一异常与参数校验.md` | 695（新建） | `2.统一异常处理/` 4 篇 + `3.LomBok参数校验/` 6 篇 |
| `02.Java/05.数据库/JPA.md` | 497（新建） | `4.JPA的用法/` 4 篇 |
| `19.MQ/延迟消息队列.md` | 374 | `13.延迟消息队列/` 5 篇 + 原 `RabbitMQ/2.进阶/2.延迟消息.md` 空壳 |
| `14.Redis/1.Redis/5.键空间通知.md` | 9 | 指引页，正文在 19.MQ 篇 |

- 17 个源文件 `git mv` 归档；`12.FullStack` 保留 54 篇（优惠券/订单/分类SKU/ORM分页/JSON泛型/小程序/Vue3 等项目实战）
- 修正 30+ 处笔误（`@ConditionOnProperty`→`@ConditionalOnProperty`、`@ResponseBody(code)`→`@ResponseStatus`、`LomBok`→`Lombok`、`@PathVaribale` 等）
- 事实修正：Redis `notify-keyspace-events` 的 `E` 是 keyevent、`K` 才是 keyspace（原文写反会导致订阅不到）
- 两处需你拍板：`@Valid`/`@Validated` 原文说反已按标准改正；`javax.*` 是 Boot 2，Boot 3 要用 `jakarta.*`
