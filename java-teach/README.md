# 科研管理后端

本项目使用 Spring Boot、Spring Security、MyBatis、MySQL 和 Redis，基于 RuoYi 框架开发，保留原模块和许可证。

- `ruoyi-teach`：科研项目、论文及既有教学业务。
- `ruoyi-framework`：认证、权限、日志及基础配置。
- `ruoyi-system`：用户、角色、菜单等系统功能。
- `ruoyi-admin`：应用启动、配置和测试。

推荐使用 Java 8/11。在仓库根目录执行 `start-project.ps1 -Rebuild -Migrate`，或按根目录 [README](../README.md) 配置数据库后构建运行。

所有 HTTP 接口统一位于 `/api/v1`。Swagger 地址为 `/api/v1/swagger-ui/index.html`，认证头为 `Auth-Token`。数据库升级脚本位于 `sql/migrations/20261228_research_acceptance.sql`，运行方式、角色权限及测试命令见根目录 README。
