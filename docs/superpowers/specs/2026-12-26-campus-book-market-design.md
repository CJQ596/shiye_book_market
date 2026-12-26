# 校园二手书交易平台设计基线

日期：2026-12-26  
状态：已按用户提供的《校园二手书交易平台-开发需求文档 v1.1》确认并进入实施

## 1. 目标与范围

交付一个可在 Java 17 + MySQL 8 + Tomcat 9 上本地运行的 SSM + JSP 课程项目，完整覆盖 FR-01 至 FR-15（P0 与 P1 全部实现）。平台只做二手书信息发布、浏览、搜索、留言和后台维护，不做支付、订单、购物车、私信。

## 2. 方案选择

- 采用需求文档指定的 **SSM + JSP + JavaBean + Servlet + MySQL 8 + Tomcat 9**，不引入 Spring Boot、前后端分离、JWT、Redis 或完整 Spring Security。
- 请求分发：`DispatcherServlet` 负责 MVC 请求；`/captcha`、`/uploads/*` 由 web.xml 中显式声明的 `CaptchaServlet`、`FileServlet` 处理。
- 分层：Controller 负责参数绑定、校验提示与视图选择；Service 负责业务规则、事务、资源归属校验；Mapper 使用 MyBatis XML 与 `#{}` 绑定；JSP 只负责展示。
- 分页统一使用 PageHelper：在 Service 内 `PageHelper.startPage(pageNo, 8)` 后立即执行 Mapper 查询并返回 `PageInfo`，不把全表加载到内存。启用 `reasonable=true`，越界页码自动回退到末页。

## 3. 与需求的严格对齐及补充决策

1. `category` 表在文档字段基础上增加 `enabled TINYINT NOT NULL DEFAULT 1`，用于落实发布时“必须是数据库中存在且启用的分类”的规则；初始 5 个分类均启用。
2. 所有表使用 InnoDB、utf8mb4_general_ci；用户、分类、二手书、留言共 4 张表，外键与需求索引齐全。
3. 上传目录位于 WAR 之外，配置在本地 `app.properties` 的 `upload.dir`；数据库只存储 UUID 文件名。应用启动时把 WAR 内自带的初始封面占位图复制到上传目录，不覆盖已存在文件。
4. 上传校验同时检查非空、扩展名白名单、5MB 大小、MIME 与扩展名一致、文件头魔数，通过后以 UUID 重命名保存。编辑时未选择新封面就保留旧封面。
5. 用户输入在 JSP 中统一用 `<c:out>` 或等价转义输出；服务端操作只使用 Session 中的当前用户 ID，从不接受表单传入的用户 ID 或角色。
6. 删除统一为逻辑删除 `status=DELETED`；删除后首页、详情、我的发布、后台列表均不可见。管理员下架/恢复只接受 `OFF_SHELF`/`ON_SALE`。
7. 验证码：4 位、120×44 PNG、Session 固定键、忽略大小写、每次校验立即删除；刷新覆盖旧值。登录/注册先校验验证码，再执行业务校验。
8. 登录成功更换 Session ID；Session 仅存 `id/username/nickname/role`。管理员登录进后台，普通用户优先回原受保护页面。
9. 修改密码只针对 Session 当前用户：原密码 BCrypt 校验 → 新密码长度/确认/不得与原密码相同 → BCrypt 重新哈希 → 更新 → Session 失效 → 登录页提示重新登录。
10. 权限：未登录访问受保护地址重定向登录；普通用户访问 `/admin/**` 返回 403 页面；Controller/Service 对编辑、删除、留言再校验资源归属/存在性。
11. 视觉方向：暖纸张色、墨绿与赭橙点缀的“校园旧书市集”编辑风；封面驱动首页，中文衬线标题配清晰无衬线正文，桌面 1366×768 四列卡片，窄屏自适应。交互由本地原生 JS 完成：验证码刷新、封面预览与客户端校验、删除确认。
12. 配置：`db.properties`、`app.properties` 被 `.gitignore` 排除，仅提交 `*.example`；交付的本地 WAR 内含本机配置以能直接运行，README 明确提醒重新配置数据库密码和上传目录。

## 4. 数据关系

- `user 1 ── N book`：用户发布多本二手书。
- `category 1 ── N book`：分类下有多本二手书。
- `book 1 ── N message`、`user 1 ── N message`：留言关联二手书与留言人。

## 5. 错误处理与测试

- 自定义 `BusinessException`/`NotFoundException`/`ForbiddenException` 由 `@ControllerAdvice` 转成统一错误 JSP（400/403/404）或 `403.jsp`，不向用户输出堆栈；未预期异常记录日志并返回 500 统一错误页。
- 表单校验失败返回原 JSP，保留可回填字段，不回显任何密码；留言、后台操作采用 POST + 重定向 + Flash 提示。
- 验收包括：Maven 构建单测/编译、真实 MySQL 建库与种子数据核对、Tomcat 部署运行、Playwright 浏览器端到端测试、HTTP 层边界与越权测试、自测记录与截图。
