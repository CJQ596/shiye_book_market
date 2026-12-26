# 拾页 · 校园二手书交易平台

> Web 应用开发课程项目 · **SSM（Spring + Spring MVC + MyBatis）+ JSP + JavaBean + Servlet + MySQL 8 + Tomcat 9**
>
> 让每一本读过的书，都在校园里继续旅行。

![首页截图](docs/screenshots/01-home.png)

> **下次运行直接看：[运行说明.md](运行说明.md)**（Windows PowerShell 命令、8080 检查、Tomcat 环境变量、停止服务、重置数据库与常见报错对照）。

## 1. 项目简介

本项目按 [校园二手书交易平台-开发需求文档.md](校园二手书交易平台-开发需求文档.md) v1.1 实现，**P0 与 P1 功能全部完成**。平台只提供二手书的信息发布、浏览、搜索、详情、留言和后台维护；买家与卖家线下联系、线下交易，不提供在线支付、订单、购物车、物流、私信或交易担保。

### 功能清单

| 编号 | 功能 | 状态 |
|---|---|---|
| FR-01 | 用户注册（图形验证码、字段校验、用户名唯一、BCrypt） | 已完成 |
| FR-02 | 用户登录、退出（统一错误提示、禁用拦截、管理员/普通用户分流、原页面回跳） | 已完成 |
| FR-03 | 自定义 Servlet 图形验证码（Java2D、120×44、忽略大小写、一次性） | 已完成 |
| FR-04 | 首页在售列表、每页 8 条、PageHelper 分页、页码越界回退 | 已完成 |
| FR-05 | 关键词模糊搜索（书名 + 描述）、分类筛选、组合查询、翻页保留条件 | 已完成 |
| FR-06 | 二手书详情、在售/已下架状态、已删除统一 404 | 已完成 |
| FR-07 | 发布二手书、MultipartFile 上传、5MB/扩展名/MIME/魔数校验、UUID 重命名 | 已完成 |
| FR-08 | 我的发布分页、编辑、可选重新上传封面、逻辑删除、确认框、归属校验 | 已完成 |
| FR-09 | 留言发布与列表、1～300 字符校验、JSP 转义防 XSS | 已完成 |
| FR-10 | 后台用户分页、禁用/启用普通用户、管理员账号保护 | 已完成 |
| FR-11 | 后台二手书分页、状态筛选、下架/恢复上架/逻辑删除 | 已完成 |
| FR-12 | LoginInterceptor / AdminInterceptor 登录与管理员权限校验 | 已完成 |
| FR-13 | FileServlet 输出上传图片、白名单文件名、目录穿越防护、404 | 已完成 |
| FR-14 | `schema.sql` 建库建表、`data.sql` 初始化演示数据、BCrypt 种子哈希 | 已完成 |
| FR-15 | 登录用户修改本人密码（原密码、二次确认、不得与原密码相同、BCrypt 重加密、Session 失效） | 已完成 |

## 2. 技术栈

| 类别 | 选型 |
|---|---|
| 语言 / 运行时 | Java 17 |
| 构建 / 打包 | Maven 3.9+，`packaging=war`，`finalName=bookmarket` |
| Web 容器 | Apache Tomcat 9.0.x（`javax.servlet` / Servlet 4.0 / JSP 2.3） |
| 容器与 Web | Spring 5.3.39、Spring MVC 5.3.39、JSTL 1.2、JSP |
| 持久层 | MyBatis 3.5.16、mybatis-spring 2.1.2、PageHelper 5.3.3 |
| 数据库 | MySQL 8.0 + `mysql-connector-j` 8.0.33 |
| 密码 | `spring-security-crypto` 5.3.13 的 `BCryptPasswordEncoder`（未引入完整 Spring Security） |
| 验证码 / 图片 | 自写 `CaptchaServlet`（Java2D）、`FileServlet`（Servlet 3.0 `Part` / `MultipartFile`） |
| 日志 | SLF4J 1.7.36 + Logback 1.2.13 |
| 测试 | JUnit 5、Spring Test、Python Playwright（真实浏览器端到端自测） |

**未使用**：Spring Boot、Thymeleaf、Vue/React 前后端分离、JWT、Redis、OSS、微服务、完整 Spring Security 过滤器链。

## 3. 本机已验证环境

| 组件 | 本机位置 / 版本 |
|---|---|
| JDK | `E:\develop\jdk17\jdk-17.0.1`（OpenJDK 17.0.1） |
| Maven | `E:\develop\apache-maven-3.9.4`（Maven 3.9.4） |
| Tomcat | `E:\develop\apache-tomcat-9.0.125`（Tomcat 9.0.125） |
| MySQL | 8.0.46，本机 `3306` 端口，MySQL80 服务运行中 |
| 数据库 | `book_market`，已用 [schema.sql](schema.sql) 与 [data.sql](data.sql) 初始化 |
| 上传目录 | `D:\Javac\shiye_book_market\upload`（位于 WAR 之外，被 `.gitignore` 忽略） |
| 当前访问地址 | **http://127.0.0.1:8080/bookmarket/** |

> 本机 Tomcat 的 `webapps` 下已部署最终 [bookmarket.war](target/bookmarket.war)，首页、登录、上传等已在真实 MySQL + Tomcat 上验证。若 Tomcat 被停止，可用 `E:\develop\apache-tomcat-9.0.125\bin\startup.bat` 启动。

## 4. 从零启动

### 4.1 准备本地配置（不要把真实密码提交到 Git）

项目只提交示例文件；真实数据库密码与上传目录放在本地配置中：

| 模板文件 | 复制为 | 需要修改的项 |
|---|---|---|
| `src/main/resources/db.properties.example` | `src/main/resources/db.properties` | `db.password` 改为本机 MySQL 密码；必要时改 `db.username`、`db.url` |
| `src/main/resources/app.properties.example` | `src/main/resources/app.properties` | `upload.dir` 改为本机可读写的绝对路径（必须在 WAR 之外） |

PowerShell 示例：

```powershell
Copy-Item src/main/resources/db.properties.example  src/main/resources/db.properties
Copy-Item src/main/resources/app.properties.example src/main/resources/app.properties
notepad src/main/resources/db.properties
notepad src/main/resources/app.properties
```

当前工作目录中已经存在本机可用的 `db.properties` / `app.properties`（均被 `.gitignore` 忽略，不在 Git 版本库中）。复制/分享项目或 WAR 前，请替换或移除其中的本机数据库密码。

### 4.2 初始化 MySQL 8

数据库名固定为 `book_market`，使用 `utf8mb4` / `utf8mb4_general_ci` / InnoDB，共 4 张业务表：`user`、`category`、`book`、`message`（`category.enabled` 为落实“启用分类”校验而增加的字段）。

在 **cmd.exe**（不是 PowerShell）中，于项目根目录执行：

```bat
mysql -uroot -p --default-character-set=utf8mb4 < schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < data.sql
```

> `schema.sql` 会重建 4 张业务表，请勿对已有生产数据执行。MySQL 8.0.16+ 才会强制执行脚本中的 `CHECK` 约束（本项目在 8.0.46 验证）。

初始化完成后手工验证：

```sql
USE book_market;
SELECT COUNT(*) FROM user;                 -- 10
SELECT COUNT(*) FROM category;             -- 5
SELECT COUNT(*) FROM book;                 -- 18（15 在售 + 2 已下架 + 1 已删除）
SELECT COUNT(*) FROM book WHERE status='ON_SALE';   -- 15
SELECT COUNT(*) FROM message;              -- 5
SELECT username, LEFT(password,4), LENGTH(password) FROM user; -- $2a$ / 60
```

### 4.3 构建与单元测试

```powershell
mvn clean test       # 运行 14 个 JUnit 测试
mvn clean package    # 运行测试并生成 target/bookmarket.war
```

本项目在 `mvn -B -ntp test` 下 14 个测试全部通过（验证码一次性、输入校验、上传校验与种子密码哈希）。若只需编译：`mvn clean package -DskipTests`。

### 4.4 部署到 Tomcat 9

1. 确保 `JAVA_HOME` 指向 JDK 17（例如本机为 `E:\develop\jdk17\jdk-17.0.1`）。
2. 把 `target/bookmarket.war` 复制到 `%CATALINA_HOME%\webapps\`：

   ```powershell
   Copy-Item target\bookmarket.war "E:\develop\apache-tomcat-9.0.125\webapps\bookmarket.war" -Force
   ```

3. 启动 Tomcat（PowerShell，先设置环境变量；8080 已在监听则跳过）：

   ```powershell
   $env:JAVA_HOME = 'E:\develop\jdk17\jdk-17.0.1'
   $env:CATALINA_HOME = 'E:\develop\apache-tomcat-9.0.125'
   $env:CATALINA_BASE = 'E:\develop\apache-tomcat-9.0.125'
   & "$env:CATALINA_HOME\bin\startup.bat"
   ```

   详细步骤与排错见 [运行说明.md](运行说明.md)。
4. 打开：**http://127.0.0.1:8080/bookmarket/**

> 不要部署到 Tomcat 10+：本项目基于 `javax.servlet`，Tomcat 10 改用 `jakarta.servlet` 会启动失败。

### 4.5 上传目录说明

- 上传目录由 `app.properties` 的 `upload.dir` 配置，位于 WAR 包之外，重新部署 WAR 不会覆盖用户上传的封面。
- 应用启动时 `FileStorageService` 会自动创建上传目录，并把 WAR 内自带的 18 张种子封面（`seed_01.jpg` … `seed_18.jpg`）复制到上传目录（不覆盖已存在文件）。
- 新发布的封面：校验非空、扩展名（JPG / JPEG / PNG / WEBP）、大小 ≤ 5MB、MIME 与扩展名一致、图片魔数后，以 `UUID.ext` 重命名保存；数据库 `book.cover_path` 只保存该相对文件名，不保存 BLOB，也不保存用户原始文件名。
- 访问路径：`/bookmarket/uploads/{fileName}`，由 `FileServlet` 输出。

## 5. 演示账号

> **以下密码仅用于课程本地演示，请勿用于任何真实服务；首次使用建议在“修改密码”中更换。**

| 用户名 | 密码 | 角色 / 状态 | 说明 |
|---|---|---|---|
| `admin` | `123456` | ADMIN / 正常 | 管理员，登录后进入后台 `/admin/books` |
| `student` | `123456` | USER / 正常 | 普通用户，昵称“林小满”，名下 9 本未删除二手书，便于演示“我的发布”分页 |
| `zhixing` | `123456` | USER / 正常 | 普通用户，昵称“陈知行” |
| `xiaoyu` | `123456` | USER / 正常 | 普通用户，昵称“苏小雨” |
| `oldbook` | `123456` | USER / 禁用 | 用于演示“账号已被禁用”登录提示 |

`data.sql` 中另有 `reading`、`bookworm`、`page_turner`、`inkdrop`、`quietreader` 五个正常普通用户（密码同为课程演示密码），用于让后台用户列表出现第 2 页。数据库中只保存 BCrypt 哈希，不保存明文密码。

演示数据分布：5 个分类（教材、教辅、文学、计算机、其他）；15 本在售（第 1 页 8 本、第 2 页 7 本）；2 本已下架；1 本已逻辑删除；5 条留言。`student` 名下共 9 本未删除二手书（我的发布第 2 页 1 条）。

## 6. 路由与架构

### 6.1 请求链路

```text
浏览器
  ├─ /captcha        → CaptchaServlet（Java2D 输出 PNG，验证码存 Session）
  ├─ /uploads/*      → FileServlet（读取 WAR 之外的 upload.dir）
  └─ 其他请求        → DispatcherServlet → Controller → Service → Mapper → MySQL
                                              ↓
                                        JSP / WEB-INF/views
```

- 根容器 `applicationContext.xml`：`db.properties` / `app.properties`、`DriverManagerDataSource`、`SqlSessionFactoryBean`、Mapper 扫描、事务管理器、PageHelper 插件、`BCryptPasswordEncoder`、Service 扫描。
- Spring MVC 子容器 `spring-mvc.xml`：Controller 扫描、`<mvc:annotation-driven/>`、静态资源 `/static/**`、`InternalResourceViewResolver`、`StandardServletMultipartResolver`、登录/管理员拦截器。
- `web.xml`：`ContextLoaderListener`、`CharacterEncodingFilter`（请求 UTF-8）、`DispatcherServlet`（映射 `/`，含 `<multipart-config>`）、`/captcha` 与 `/uploads/*` Servlet 映射、Session 30 分钟、错误页 400/403/404/405/413/500。
- 分层：Controller 负责参数校验与视图选择；Service 负责业务规则、事务、资源归属；Mapper XML 全部使用 `#{}` 参数绑定；JSP 使用 JSTL 输出。

### 6.2 路由清单

| 页面 / 操作 | 路由 | 方法 | 权限 |
|---|---|---|---|
| 首页 / 在售列表（`/` 重定向 `/books`） | `/`、`/books` | GET | 公开 |
| 登录 / 注册 | `/login`、`/register` | GET / POST | 公开 |
| 验证码 | `/captcha` | GET | 公开 |
| 退出 | `/logout` | GET | 登录 |
| 修改本人密码 | `/password` | GET / POST | 登录 |
| 二手书详情 | `/books/detail?id=` | GET | 公开 |
| 发布二手书 | `/books/publish` | GET / POST | 登录 |
| 编辑本人二手书 | `/books/edit?id=` | GET / POST | 登录且为本人 |
| 删除本人二手书（逻辑删除） | `/books/delete` | POST | 登录且为本人 |
| 我的发布 | `/my/books` | GET | 登录 |
| 提交留言 | `/messages/add` | POST | 登录 |
| 后台二手书列表 / 状态筛选 | `/admin/books` | GET | ADMIN |
| 后台下架 / 恢复上架 | `/admin/books/status` | POST | ADMIN |
| 后台删除二手书 | `/admin/books/delete` | POST | ADMIN |
| 后台用户列表 | `/admin/users` | GET | ADMIN |
| 后台禁用 / 启用普通用户 | `/admin/users/status` | POST | ADMIN |
| 上传图片 | `/uploads/{fileName}` | GET | 公开（白名单 + 防穿越） |

未登录访问受保护 GET 页面时，`LoginInterceptor` 会把原站内地址记入 Session，登录成功后普通用户可回到原页面；管理员始终进入后台首页。普通用户访问 `/admin/**` 返回 **403** 页面（包括直接 POST 管理接口）。

### 6.3 关键业务规则

- **分页**：PageHelper `reasonable=true`，首页/我的发布/后台二手书/后台用户均为每页 8 条，页码越界自动回退到末页；`pageNo` 非法时按第 1 页处理。分页组件显示当前页/总页数/总条数/每页条数、上一页、下一页和页码，并保留关键词、分类或状态筛选条件。
- **状态机**：`ON_SALE`（在售）、`OFF_SHELF`（已下架）、`DELETED`（已逻辑删除）。首页只展示 `ON_SALE`；详情允许在售/已下架，已删除返回统一 404（二手书不存在或已下架）；我的发布与后台不展示 `DELETED`。管理员只能在在售/已下架间切换或逻辑删除。
- **权限**：Session 只保存 `LoginUser(id, username, nickname, role)`，不含密码；编辑/删除以 `sellerId = Session 当前用户 id` 校验；管理员用户管理只允许修改 `role='USER'`，服务端拒绝修改任何 ADMIN（包括自己）的状态；留言只能以当前 Session 用户身份提交。
- **修改密码**：原密码 BCrypt 校验 → 新密码 6～20 位 → 二次确认 → 不得与原密码相同 → BCrypt 重新哈希写入 → 当前 Session 失效 → 重定向登录页并提示“密码修改成功，请使用新密码重新登录”。失败时留在本页、表单不回显任何密码。
- **错误处理**：`BusinessException` → 400 统一错误页；`ForbiddenException` → 403 页面；`NotFoundException` → 404 页面；`MaxUploadSizeExceededException` → 413 页；其他异常记录日志并显示 500 通用页，不向用户显示堆栈。
- **输入转义**：JSP 中所有用户输入（书名、描述、昵称、留言、关键词、后台 Flash 消息等）使用 `<c:out>` 或等价转义；留言中的 `<script>`、`<img onerror>` 等按纯文本显示。

## 7. 项目结构

```text
shiye_book_market/
├─ pom.xml                               Maven WAR 工程
├─ schema.sql / data.sql                 建库建表与初始化数据
├─ README.md
├─ docs/
│  ├─ ER.md                              ER 图 Mermaid 源码与关系说明
│  ├─ er-diagram.png                     渲染后的数据库 ER 图
│  ├─ er-diagram.html                    ER 图可再渲染源文件
│  ├─ SELF-TEST.md                       构建、单元、端到端自测记录
│  ├─ screenshots/                       12 张功能截图
│  └─ superpowers/                       需求/设计/实施计划过程文档
├─ scripts/generate_seed_covers.py       离线生成 18 张种子封面（Pillow）
├─ src/main/java/com/nchu/bookmarket/
│  ├─ controller/                        Auth / Book / Message / Admin / GlobalExceptionHandler
│  ├─ service/ + service/impl/           User / Category / Book / Message 业务接口与实现
│  ├─ service/FileStorageService.java    上传目录初始化、封面校验与 UUID 保存
│  ├─ mapper/                            User / Category / Book / Message Mapper 接口
│  ├─ entity/                            User / Category / Book / Message / LoginUser JavaBean
│  ├─ dto/BookForm.java                  表单回填对象
│  ├─ interceptor/                       LoginInterceptor、AdminInterceptor
│  ├─ servlet/                           CaptchaServlet、FileServlet
│  ├─ listener/JdbcCleanupListener.java  停止/热部署时清理 MySQL 驱动线程
│  ├─ exception/ + util/                 业务异常、校验与验证码工具
├─ src/main/resources/
│  ├─ applicationContext.xml / spring-mvc.xml / mybatis-config.xml / logback.xml
│  ├─ mapper/*.xml                       MyBatis XML（#{} 绑定）
│  ├─ seed-covers/seed_01.jpg…18.jpg     种子封面素材（打包进 WAR）
│  ├─ db.properties.example / app.properties.example
│  └─ db.properties / app.properties     本地配置（已 .gitignore）
├─ src/main/webapp/
│  ├─ WEB-INF/web.xml
│  ├─ WEB-INF/views/                     login/register/password/index/book_detail/book_form
│  │                                     my_books/admin_users/admin_books/403/error JSP
│  │                                     header.jspf / footer.jspf / pagination.jspf
│  └─ static/css/style.css、static/js/app.js、static/images/*
└─ src/test/java/                        14 个 JUnit 测试
```

## 8. 交付物索引

| 交付物 | 位置 |
|---|---|
| Maven 源码工程 | 本目录 |
| 数据库建表 / 初始化脚本 | [schema.sql](schema.sql)、[data.sql](data.sql) |
| 可部署 WAR | [target/bookmarket.war](target/bookmarket.war)（约 15MB，内含本机 `db.properties` / `app.properties`，对外分享前请处理） |
| ER 图（数据库设计） | [docs/ER.md](docs/ER.md)、[docs/er-diagram.png](docs/er-diagram.png) |
| 功能截图 | [docs/screenshots/](docs/screenshots/)（共 12 张，见下表） |
| 自测记录 | [docs/SELF-TEST.md](docs/SELF-TEST.md) |
| 本 README | 环境要求、建库、配置、构建、部署、账号、路由、风险边界 |

### 截图清单

| 文件 | 内容 |
|---|---|
| `01-home.png` | 游客首页：Hero、搜索、分类筛选、8 本书卡、分页、页脚 |
| `02-login.png` | 登录页（含图形验证码、刷新入口、找回/注册入口） |
| `03-register.png` | 注册页（非密码字段、手机号选填、密码与验证码） |
| `04-book-detail.png` | 详情页（封面、价格、品相、状态、卖家、描述、留言区、本人操作条） |
| `05-publish-book.png` | 发布二手书（字段校验提示、封面上传、实时预览、发布建议） |
| `06-edit-book.png` | 编辑二手书（回填原始值、当前封面、可选更换） |
| `07-my-books.png` | 我的发布（8 行记录、在售状态、编辑/详情/删除、分页总数） |
| `08-change-password.png` | 修改密码页（原密码、新密码、二次确认、安全说明） |
| `09-admin-books.png` | 后台二手书列表（17 条、3 页、状态筛选、下架/删除操作） |
| `10-admin-users.png` | 后台用户列表（10 条、2 页、管理员受保护、禁用/启用） |
| `11-forbidden-403.png` | 普通用户访问 `/admin/books` 的 403 页面 |
| `12-search-empty.png` | 无匹配结果时的空状态“没有找到相关二手书” |

> 截图 04、05、06、07、08 使用普通用户 `student` 登录态，09、10 使用管理员登录态；截图前数据库已重置为干净种子状态。

## 9. 安全边界与课程演示说明

1. 密码仅以 BCrypt 不可逆哈希保存（`$2a$`，长度 60）；页面、日志、Session 和 Cookie 均不保存或回显密码。
2. 登录/注册验证码保存在 Session 固定属性，校验一次后立即删除，刷新或重新生成后旧验证码不可再用；验证码不区分大小写。
3. 登录成功调用 `request.changeSessionId()` 更换 Session ID，降低会话固定风险。
4. 密码不写入 Cookie；表单通过 **HTTP POST** 提交。本项目按课程要求只做本机 HTTP 演示，**未启用 HTTPS**，因此登录密码与验证码在网络层是明文传输；仅限本地教学演示，真实环境必须使用 HTTPS 并加强 Cookie/SameSite/CSRF/限流等保护。
5. 演示账号与固定初始密码是公开的课程演示数据；真实部署必须删除/更换。
6. 按需求文档 8.4.10，本期**未强制实现 CSRF Token**；写操作优先 POST，删除不使用 GET；如改造为真实系统应增加 CSRF Token 与更严格的安全响应头。
7. 上传仅允许 JPG/JPEG/PNG/WEBP，同时检查扩展名、MIME、大小与魔数，UUID 重命名并存放于 WAR 之外；`FileServlet` 使用文件名白名单、正则限制和 `toRealPath()` 防目录穿越；不提供上传目录列表。
8. SQL 全部使用 MyBatis `#{}` 预编译参数，禁止字符串拼接用户输入；用户输入在 JSP 统一转义，已验证留言 XSS 不执行。
9. 管理操作、资源归属与角色校验均在服务端执行，隐藏按钮不是权限控制；篡改 id 不能修改/删除他人二手书，普通用户访问后台（含直接 POST）返回 403。

## 10. 测试与验收

- JUnit：`mvn -B -ntp test` → **Tests run: 14, Failures: 0, Errors: 0, Skipped: 0**。
- 真实环境：MySQL 8.0.46 + Tomcat 9.0.125 + Chrome 159.0.8154.113（Playwright headless）；已逐项走通注册/登录/退出/改密、验证码、分页/搜索/分类、发布上传、编辑封面、删除确认、留言 XSS、后台用户与二手书管理、未登录重定向、403、越权、非法上传、目录穿越等。
- 详细用例、实际结果与测试后清理记录见 [docs/SELF-TEST.md](docs/SELF-TEST.md)。

### 重置数据与清理上传（重新演示前）

```bat
mysql -uroot -p --default-character-set=utf8mb4 < schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < data.sql
```

上传目录中 `seed_01.jpg` … `seed_18.jpg` 为自带种子封面，其余文件是用户上传；若要完全重置，可在停止 Tomcat 后删除整个 `upload` 目录（下次启动会自动重建并复制种子封面），或仅删除非 `seed_*.jpg` 文件。

## 11. 常见问题

| 现象 | 排查 |
|---|---|
| 启动后 404 | 确认 WAR 名为 `bookmarket.war`，访问地址包含 `/bookmarket/` 上下文 |
| 数据源连接失败 | 检查 `db.properties` 的账号、密码、`db.url` 端口；确认 MySQL 服务已启动、`book_market` 已初始化 |
| 页面中文乱码 | 确认 JSP 页面 `pageEncoding=UTF-8`、Tomcat URI 编码为 UTF-8、数据库连接串 `characterEncoding=UTF-8`、导入 SQL 时 `--default-character-set=utf8mb4` |
| 上传封面 404 | 检查 `app.properties` 的 `upload.dir` 是否存在且 Tomcat 进程有读写权限；重启应用后会自动复制种子封面 |
| `ClassNotFoundException: javax.servlet.*` | 使用了 Tomcat 10+ 或 Spring 6；应使用 Tomcat 9 与 Spring 5.3.x |
| 修改密码后旧页面操作跳登录 | 这是预期安全行为：修改成功后当前 Session 失效，需要新密码重新登录 |
| 被禁用的 `oldbook` 无法登录 | 预期行为；管理员可在 `/admin/users` 启用普通用户 |

## 12. 不在本期范围

在线支付、订单、购物车、退款；私信聊天、站内通知、收藏、推荐算法；第三方登录、短信验证码、邮箱验证；忘记密码/找回密码；图片压缩、水印、多图上传、云对象存储；前后端分离（Vue/React）、JWT、分布式部署、Redis、消息队列、微服务；手机 App、小程序；高并发、安全审计、等保等生产系统要求。

---

本项目仅用于课程学习与本地演示，不适用于真实交易场景。
