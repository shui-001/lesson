# 慢性病饮食助手新技术应用说明

## 1. 项目技术概览

Chronic Disease Diet Assistant 是一个基于 Spring Boot 3.5.15 的慢性病饮食管理系统。项目采用 MVC 分层结构，使用 Thymeleaf 渲染页面，MyBatis 访问 MySQL 数据库，并结合 Bootstrap、Chart.js 完成响应式界面和健康指标可视化。

系统当前包含普通用户端和管理员端。普通用户可以维护个人档案、健康指标、会员申请、饮食推荐和推荐历史；管理员可以进入后台管理用户、食物库、疾病规则、会员申请、全部档案、全部指标、全部推荐记录和操作日志。

## 2. Spring Boot 3.x MVC 分层开发

项目使用 Spring Boot 3.5.15 作为基础框架，代码按 Controller、Service、Mapper、Model 分层组织。

- Controller 负责接收页面请求，例如 `AuthController`、`DietRecommendationController`、`HealthIndicatorController`、`AdminController`。
- Service 负责业务规则，例如指标范围校验、BMI 计算、健康风险判断、会员开通、饮食推荐生成。
- Mapper 负责数据库访问，使用 MyBatis 注解 SQL 完成增删改查。
- Model 保存用户、档案、指标、食物、推荐记录、操作日志等业务对象。

这种分层方式降低了页面、业务规则和数据库操作之间的耦合，便于后续扩展管理员端、会员中心和审计日志。

## 3. Thymeleaf 服务端模板渲染

项目没有采用前后端分离，而是使用 Thymeleaf 直接渲染 HTML 页面。页面模板位于 `src/main/resources/templates`。

主要应用点：

- 使用 `th:href`、`th:src` 引入静态资源。
- 使用 `th:if` 控制普通用户和管理员导航显示。
- 使用 `th:each` 渲染档案、食物、指标、推荐记录、操作日志等列表。
- 使用 `th:object` 和 `th:field` 绑定表单对象。
- 使用 `fragments/layout.html` 复用导航栏和消息提示。

该方案适合课程项目和管理系统，页面请求链路清晰，后端可以直接控制权限和数据范围。

## 4. MyBatis 注解式持久层

项目使用 MyBatis Spring Boot Starter 3.0.5，Mapper 接口通过 `@Select`、`@Insert`、`@Update`、`@Delete` 编写 SQL。

应用示例：

- `UserAccountMapper` 管理账号、角色、会员状态。
- `HealthIndicatorRecordMapper` 管理健康指标记录。
- `RecommendationRecordMapper` 保存推荐历史。
- `OperationLogMapper` 保存系统操作日志。
- `MembershipRequestMapper` 管理会员支付确认申请。

相比在 XML 中维护 SQL，注解式 Mapper 更直观，适合当前项目规模，也便于快速定位字段和表之间的对应关系。

## 5. MySQL 与 utf8mb4 初始化脚本

项目使用 MySQL 作为主要数据库，配置位于 `src/main/resources/application.properties`。正式初始化脚本为 `src/main/resources/schema-mysql.sql`。

数据库脚本包含：

- `SET NAMES utf8mb4`，避免中文初始化乱码。
- 表级 `utf8mb4` 字符集和 `utf8mb4_unicode_ci` 排序规则。
- 外键约束，保证用户、档案、指标、推荐记录、会员申请之间的数据关系。
- 初始管理员账号、初始普通用户账号、食物库样例数据和健康指标样例数据。

当前配置使用 `spring.sql.init.mode=${DB_INIT_MODE:never}`，默认不会反复重建 MySQL 数据。需要重新初始化时可显式设置 `DB_INIT_MODE=always`，但这会重建表并清空原数据。

## 6. BCrypt 密码加密

项目引入 `spring-security-crypto`，在 `UserService` 中使用 `BCryptPasswordEncoder` 对密码加密和校验。

核心作用：

- 注册时不保存明文密码，只保存 BCrypt 哈希。
- 登录时使用 `matches` 校验密码。
- 修改密码时重新生成哈希。

这比简单 MD5 或明文存储更安全，也符合现代 Web 系统的基本密码保护要求。

## 7. Session 登录与角色权限控制

项目使用 Session 保存登录态：

- `loginUserId`
- `loginUsername`
- `loginUserRole`
- `loginUserMember`

`LoginInterceptor` 拦截未登录请求，`AdminInterceptor` 限制 `/admin/**` 只能管理员访问。登录和注册页面提供普通用户、管理员两种身份选择，后端会校验所选身份是否和账号角色匹配。

权限规则：

- 普通用户只能管理自己的健康档案、指标记录和推荐历史。
- 管理员可以查看全部用户、全部档案、全部指标、全部推荐记录和操作日志。
- 食物库维护入口只对管理员开放，普通用户只浏览和筛选。
- 饮食推荐对管理员直接开放，对普通用户要求会员状态已开通。

## 8. 管理员后台与操作日志审计

管理员端入口为 `/admin`，后台包含用户管理、档案查看、指标查看、推荐记录查看、疾病规则查看、会员审核和操作日志。

操作日志由 `operation_logs` 表、`OperationLogMapper`、`OperationLogService` 组成。系统会记录登录、注册、角色调整、档案保存删除、指标新增删除、推荐生成删除、食物维护、会员申请和会员审核等关键操作。

日志支持：

- `/admin/logs` 查看最近操作。
- `/admin/users/{id}/logs` 查看某个用户或管理员的操作历史。

这让系统具备基础审计能力，管理员可以追踪谁在什么时候做了什么操作。

## 9. Chart.js 健康指标可视化

项目引入本地 Chart.js 文件 `src/main/resources/static/vendor/chart/chart.umd.min.js`，避免依赖外部 CDN。

应用位置：

- 饮食推荐结果页展示本次输入指标柱状图。
- 指标趋势模块展示最近健康指标趋势。

可视化指标包括空腹血糖、糖化血红蛋白、血压、总胆固醇、甘油三酯、尿酸、BMI 等。相比纯文本列表，图表更适合观察指标变化趋势和异常情况。

## 10. Bootstrap 响应式界面

项目使用本地 Bootstrap 静态资源，结合自定义 `app.css` 完成页面布局和视觉优化。

主要应用：

- 登录、注册卡片式页面。
- 首页工作台功能卡片。
- 管理员后台统计卡片和表格。
- 指标趋势图、异常指标卡片、BMI 展示。
- 饮食推荐页使用更宽的 `container-fluid recommendation-page` 布局，生成结果后左右分栏展示表单、风险摘要、图表和食谱。

这种方式可以快速构建统一风格的管理系统界面，同时保持移动端和桌面端可用。

## 11. 健康指标校验、BMI 和风险判断

项目在 `HealthIndicatorService` 和 `DietRecommendationService` 中实现了健康指标业务规则。

指标保存前会校验范围：

- 空腹血糖：0 到 50 mmol/L
- 糖化血红蛋白：0 到 20%
- 收缩压：40 到 260 mmHg
- 舒张压：30 到 180 mmHg
- 总胆固醇：0 到 30 mmol/L
- 甘油三酯：0 到 50 mmol/L
- 尿酸：0 到 1500 umol/L
- 身高：50 到 250 cm
- 体重：20 到 300 kg

系统还会计算 BMI，并根据血糖、血压、血脂、尿酸等异常项数量生成低风险、中风险、高风险提示。

## 12. 会员中心与人工审核流程

项目新增会员中心，用于控制普通用户是否可以使用饮食推荐功能。

流程：

1. 普通用户进入会员中心。
2. 点击成为会员并查看微信收款码。
3. 用户点击“已支付”提交确认。
4. 管理员在后台会员中心人工确认。
5. 系统更新用户会员状态，普通用户即可使用饮食推荐。

该设计没有接入真实支付接口，适合课程项目演示，也保留了后续扩展第三方支付回调的空间。

## 13. 测试与可维护性

项目包含服务层测试：

- `DietRecommendationServiceTests` 验证多疾病推荐、BMI、风险等级、初始密码哈希。
- `HealthIndicatorServiceTests` 验证健康指标范围校验。

常用测试命令：

```powershell
$env:JAVA_HOME='C:\Users\lenovo\.jdks\ms-17.0.19'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd test
```

通过这些测试可以快速验证核心业务规则是否仍然可用。

## 14. 项目创新点总结

本项目的新技术和亮点主要体现在以下方面：

- 使用 Spring Boot 3.x 构建分层 Web 应用。
- 使用 MyBatis 注解式 SQL 管理业务数据。
- 使用 Thymeleaf 实现服务端页面渲染和角色化页面展示。
- 使用 BCrypt 保护用户密码。
- 使用 Session、拦截器和角色字段实现普通用户 / 管理员权限隔离。
- 使用 Chart.js 将健康指标和推荐结果可视化。
- 使用 utf8mb4 MySQL 初始化脚本解决中文数据存储问题。
- 使用操作日志实现基础审计追踪。
- 使用会员申请和管理员人工确认实现推荐功能访问控制。
- 使用健康指标范围校验、BMI 计算和风险分级提升慢性病饮食推荐的业务完整性。
