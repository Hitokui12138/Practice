## 0825
- Java Web Project
- Servlet
### 1.新建一个Dynamic Web Project
1. 先看一下Servlet规范
    - test 根目录
        - WEB-INF 
            - classes
            - lib (存放Web应用需要用到的jar包,jdbc等等)
            - web.xml(重要*,包含配置和部署信息)
        - 各种JSP文件
2. 新建一个Dynamic Web Project
- 带颜色的表示是后来加的
    - src/main
        - java
            - com
                - `DAO,Entity等`
            - `druid.properties`
        - webapp
            - `bootstrap`
            - META-INF
            - WEB-INF
                - lib
                    - `druid-0.1.jar等`
                - `web.xml`
            - `JSP文件`

- web.xml可以参考tomcat的conf下面的那个web.xml
- 建项目时有个`Create a new local server`选项,复制一份配置文件,这样就不用每次都去tomcat改了
- `Generate web.xml`
### 2. Tomcat 目录结构（合并自 `4.Servlet复习/1.HTTP协议.md`）

| 目录 | 作用 |
|---|---|
| `bin` | 启停脚本（`startup.sh` / `startup.bat`、`shutdown.*`） |
| `conf` | 配置：`server.xml`（端口、编码、Connector）、`web.xml`（项目模板，可复制进项目） |
| `lib` | 服务器自身用的 jar，不是项目的 jar |
| `logs` | 日志 |
| `temp` | 临时文件（上传中转），重启会清空 |
| `webapps` | 部署的 Web 应用目录 |
| `work` | JSP 编译后的 class 与源文件 |

### 3. Servlet

**工作流程（6 步）**

1. 浏览器发请求，按 Host 找到 Tomcat
2. 按请求行里的路径匹配 `web.xml` / `@WebServlet` 的映射，找到具体 Servlet
3. 容器创建 Servlet 实例（只创建一次，之后复用）
4. 调用 `service()`，同时创建并注入 `req` / `resp`
5. 用 `req` 取参数，用 `resp` 写响应
6. 容器把响应回给客户端

**一次请求的详细流程（8 步）**

1. 客户端发 HTTP 请求
2. 容器接收
3. 创建 `HttpServletRequest`，把请求信息封装进去
4. 创建 `HttpServletResponse`
5. 调用 `HttpServlet.service(req, resp)`
6. `HttpServlet` 内部判断 GET/POST，转调 `doGet` / `doPost`
7. 业务代码通过 `req` 取数据、通过 `resp` 输出
8. 容器把响应结果回传客户端

**三种实现方式**

| 方式 | 说明 |
|---|---|
| 实现 `Servlet` 接口 | 最底层，要自己写 `init/service/destroy`，不推荐 |
| 继承 `GenericServlet` | 抽象类，只需实现 `service()` |
| 继承 `HttpServlet` | **推荐**，直接重写 `doGet` / `doPost` |

> 为什么推荐继承 `HttpServlet` 并重写 `doGet/doPost`，而不是重写 `service()`：父类的 `service()` 已经做了「判断请求方式 → 分发到 doGet/doPost」「缓存协商（避免反复返回静态资源）」这些事，重写它等于把这些能力丢掉。
1. Servlet的生命周期
    1.	实例化: 访问servlet的网址时实例化,仅一次
    2.  初始化: 实例化的同时初始化,仅一次
    3.	服务/Service: 每次调用都会执行一次
    4.	销毁: 关闭服务器后销毁所有servlet实例,仅一次
2. Servlet接口
- 创建一个类实现Servlet接口,重写以下方法:
    1. void init(ServletConfig config)
    2. void service(ServletRequest req, ServletResponse res)
    3. destroy(),销毁前调用
    4. doGet
    5. doPost
3. service()方法
    1. 网页输出
    ```java
    //通过字符流把数据显示到网页上
    PrintWriter writer = res.getWriter();
	writer.print("Hello Servlet");
    ```
    2. 如何让客户端来调用这个类?(Servlet的部署)
        - Servlet 应用程序位于路径 `<Tomcat-installation-directory>/webapps/ROOT` 下 
        - 类文件放在 `<Tomcat-installation-directory>/webapps/ROOT/WEB-INF/classes` 中
        - 假如`com.myorg.MyServlet`,那么这个 Servlet 类必须位于 `WEB-INF/classes/com/myorg/MyServlet.class` 中

    3. 通过web.xml来发布自己写的java类
        - `<Tomcat-installation-directory>/webapps/ROOT/WEB-INF/` 的 web.xml 文件
        - 分为注册和映射两步
         - 这样就可以通过`http://localhost/HelloServlet/test`调用这个servlet了
    ```xml
    <!-- 1.注册 -->
    <servlet><!-- 1.1 注册 -->
  	    <servlet-name>HelloServlet</servlet-name><!-- 最好和项目名一致 -->
  	    <servlet-class>com.servlet.HelloServlet</servlet-class>
    </servlet>
  
    <servlet-mapping><!-- 1.2 映射 -->
  	    <servlet-name>HelloServlet</servlet-name><!-- 与上面一致 -->
  	    <url-pattern>/test</url-pattern><!-- 必须以斜杠开头 -->
    </servlet-mapping>
    ```
    4. xml保存慢的问题
            - Windos->perference->Validation
    5. 重启servlet的三种情况
            1. 修改了web.xml
            2. 新建了新的Servlet类
            3. 导入了新的jar包

4. 多映射与生命周期
5. 注解开发,最佳实践(重要)
6. 为什么要重写doGet()方法
    - 父类的service()有调用请求的作用,如果重写之后,父类的service就失效了
    - 父类service有缓存协商功能,能避免反复调用静态资源
    - 因此只重写doGet和doPost

