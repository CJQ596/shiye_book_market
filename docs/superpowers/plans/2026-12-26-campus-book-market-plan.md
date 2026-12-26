# 校园二手书交易平台实施计划

> 依据：`校园二手书交易平台-开发需求文档.md` v1.1 与 `docs/superpowers/specs/2026-12-26-campus-book-market-design.md`。需求文档已由用户提供并要求直接开发，视为已确认的设计基线。

**Goal:** 交付可部署、可演示、通过验收的 SSM + JSP 校园二手书交易平台。  
**Architecture:** Spring 容器管理 Service/Mapper/事务，Spring MVC 分发请求到 Controller，MyBatis + PageHelper 访问 MySQL，JSTL/JSP 渲染视图，自写 Servlet 输出验证码与上传图片。  
**Tech Stack:** Java 17, Maven WAR, Spring 5.3.x, Spring MVC 5.3.x, MyBatis 3.5.x, mybatis-spring 2.x, PageHelper 5.x, JSTL 1.2, mysql-connector-j, spring-security-crypto, Tomcat 9, MySQL 8。

## 文件地图

- 工程：`pom.xml`、`.gitignore`、`README.md`
- 配置：`src/main/resources/applicationContext.xml`、`spring-mvc.xml`、`mybatis-config.xml`、`logback.xml`、`*.properties.example`、`src/main/webapp/WEB-INF/web.xml`
- 实体与 DTO：`src/main/java/com/nchu/bookmarket/entity/{User,Category,Book,Message,LoginUser}.java`、`dto/BookForm.java`
- 数据访问：`mapper/{User,Category,Book,Message}Mapper.java` 与 `src/main/resources/mapper/*.xml`
- 业务：`service/{User,Book,Category,Message}Service.java`、`service/impl/*Impl.java`、`service/FileStorageService.java`
- 控制层：`controller/{Auth,Book,Admin,Message,GlobalExceptionHandler}.java`
- 拦截器：`interceptor/{LoginInterceptor,AdminInterceptor}.java`
- Servlet：`servlet/{CaptchaServlet,FileServlet}.java`
- 工具/异常：`util/{CaptchaUtil,ValidationUtil}.java`、`exception/{BusinessException,NotFoundException,ForbiddenException}.java`
- 视图：`src/main/webapp/WEB-INF/views/*.jsp`、`header.jspf`、`footer.jspf`
- 静态资源：`src/main/webapp/static/{css/style.css,js/app.js,images/*}`
- 数据：`schema.sql`、`data.sql`
- 文档与交付：`docs/{ER.md,er-diagram.png,SELF-TEST.md,screenshots/*}`、`target/bookmarket.war`

## Task 1：工程与 SSM 骨架

- [ ] 创建 Maven WAR 工程与全部依赖，`finalName=bookmarket`，Java 17，UTF-8。
- [ ] 配置 web.xml：ContextLoaderListener、UTF-8 字符过滤器、DispatcherServlet 与 multipart-config、验证码/文件 Servlet 映射、Session 超时、错误页。
- [ ] 配置 applicationContext.xml：properties、数据源、SqlSessionFactoryBean、Mapper 扫描、事务、PageHelper、BCryptPasswordEncoder。
- [ ] 配置 spring-mvc.xml：Controller 扫描、JSP 视图解析器、静态资源、拦截器、StandardServletMultipartResolver。
- [ ] 验证：`mvn -q -DskipTests package` 成功产出 WAR。

## Task 2：数据库 + 种子数据 + 占位封面

- [ ] 编写 `schema.sql`：`book_market`、4 张表、索引、外键、`category.enabled`。
- [ ] 用 Spring BCrypt 为演示密码生成 `$2a$` 哈希，编写 `data.sql`：共 10 个用户（1 管理员、8 个正常普通用户、1 个禁用演示用户）、5 分类、15 本 ON_SALE + 2 本 OFF_SHELF + 1 本 DELETED；student 名下 9 本未删除便于演示“我的发布”分页。
- [ ] 生成 18 张本地种子封面 JPG 与默认占位图/站点图标，放入 `src/main/resources/seed-covers/`。
- [ ] 导入 MySQL 并核对：ON_SALE=15、非删除=17、用户=5、分类=5、留言若干。

## Task 3：用户、验证码、密码与拦截器

- [ ] 实体/登录用户对象 + UserMapper：按用户名/ID 查询、插入、更新密码、更新普通用户状态、分页列表。
- [ ] CaptchaServlet + CaptchaUtil：Java2D 120×44 PNG、固定 Session 属性、忽略大小写、一次性校验。
- [ ] UserService：注册字段校验/唯一性/BCrypt、登录失败统一提示/禁用拦截、修改密码全部规则。
- [ ] AuthController：`/login`、`/register`、`/logout`、`/password`；原页面回跳、管理员进后台、修改成功失效 Session 并提示。
- [ ] LoginInterceptor + AdminInterceptor：未登录 302 至登录、普通用户访问后台 403。
- [ ] 验证：错误/一次性验证码、重复用户名、登录失败统一提示、禁用用户、密码修改原密码错误/成功后新旧密码切换。

## Task 4：二手书 + 上传 + 我的发布 + 留言

- [ ] BookMapper XML：在售筛选/搜索/分类/排序、本人未删除列表、后台未删除列表与状态筛选、详情、插入、本人更新、逻辑删除、管理员状态更新。
- [ ] FileStorageService：启动建目录/复制种子封面、5MB/扩展名/MIME/魔数校验、UUID 文件保存、失败清理。
- [ ] BookServiceImpl：分页查询、字段校验+启用分类校验、发布/编辑事务、本人鉴权、管理员状态流转与删除。
- [ ] BookController + MessageController：`/books`、`/books/detail`、`/books/publish`、`/books/edit`、`/books/delete`（POST）、`/my/books`、`/messages/add`（POST）；错误时保留可回填内容。
- [ ] FileServlet：合法文件名白名单、目录穿越防护、正确 Content-Type、不存在 404。
- [ ] 验证：15 条在售 2 页且第二页 7 条、组合筛选保留参数、非法上传/超大文件拒绝、本人/他人/未登录权限、留言 XSS 转义与长度校验。

## Task 5：后台管理

- [ ] AdminController：`/admin` → 后台二手书列表，`/admin/books` 状态筛选 + 分页，`/admin/books/status`、`/admin/books/delete`；`/admin/users` 分页，`/admin/users/status`。
- [ ] 业务规则：管理员不能修改任何 ADMIN 状态（含自己）；普通用户可禁用/启用；删除后各列表消失；非法状态拒绝。
- [ ] 验证：普通用户 403、未登录跳登录、后台每页 8 条、分页总数正确、下架/恢复/删除/禁用生效。

## Task 6：JSP + CSS + JS 全部页面

- [ ] `header.jspf/footer.jspf`、`login.jsp`、`register.jsp`、`password.jsp`、`index.jsp`、`book_detail.jsp`、`book_form.jsp`、`my_books.jsp`、`admin_users.jsp`、`admin_books.jsp`、`403.jsp`、`error.jsp`。
- [ ] 完成“暖纸张 × 墨绿 × 赭橙”的校园旧书市集视觉；1366×768 四列书卡；全站统一提示、空状态、状态徽章、分页组件。
- [ ] app.js：验证码点击/“换一张”刷新、上传前预览+大小类型校验、删除确认；不引入前端框架或外链资源。
- [ ] 全站输出审查：用户文本统一 `<c:out>`，表单值同样转义；无外链导致 404。

## Task 7：真实环境构建、部署与修复

- [ ] 复制本地配置到被忽略的 `db.properties`/`app.properties`，导入 `schema.sql`、`data.sql`。
- [ ] `mvn clean package`，将 `target/bookmarket.war` 部署到 `E:\develop\apache-tomcat-9.0.125\webapps`；启动或重启 Tomcat 9（注意只管理本项目进程）。
- [ ] 验证 `http://127.0.0.1:8080/bookmarket/` 可访问，检查 catalina 日志无异常，静态资源/CSS/JS/封面/验证码 200。

## Task 8：验收测试、截图与文档交付

- [ ] 用 Playwright（系统 Chrome）和真实 MySQL/Tomcat 走通：游客浏览/搜索/分类/分页/详情、注册、登录、改密、发布上传、编辑/删除、留言 XSS、管理员全部操作、越权/403/未登录跳转。
- [ ] 实测验证码复用失败、错误提示、重复用户名、超大/伪造上传拒绝、页码越界回退、编辑后新封面显示。
- [ ] 根据测试结果修复问题并回归；重置为干净种子数据。
- [ ] 生成 README、ER 图（Mermaid 源 + 图片）、`docs/SELF-TEST.md` 自测记录、`docs/screenshots/` 关键页面截图。
- [ ] 最终 `mvn clean package`，确认 WAR、SQL、文档均存在；将项目初始化为 Git 仓库并提交（不含本地密码文件与上传临时文件）。
