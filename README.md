# 科研项目与论文管理系统

Vue 3 与 Spring Boot 前后端分离的课程项目。Web 提供科研项目、论文管理、项目关联论文、实时统计及操作动态；另有 uni-app 小程序和既有教学模块。

## 技术栈

- Web：Vue 3、TypeScript、Vite 2、Element Plus、Vuex、Axios、ECharts 5。
- 后端：Java 8/11、Spring Boot 2.5、Spring Security、MyBatis、PageHelper、MySQL 8.0、Redis、Swagger。
- 小程序：uni-app、Vue 3、Vite 5，可构建微信小程序和 H5。
- 基于 RuoYi 等现有模板开发，原框架许可和署名见各模块 LICENSE。

## 本地启动

准备 JDK 8/11、Maven、Node.js、MySQL 8.0，保证 MySQL 已启动。后端当前会启动内置 Redis，占用本机 6379；不要同时运行第二个后端实例。

1. 首次搭建：创建 `vueworkdb_teach` 数据库，使用 MySQL 客户端导入根目录 `vueworkdb_teach.sql`。此文件包含建表及示例数据，只用于新库，禁止覆盖已有数据库。已有项目库跳过导入。
2. 在根目录运行：

   ```powershell
   .\start-project.ps1 -Rebuild -Migrate
   ```

   按提示输入本机 MySQL 密码。`-Migrate` 执行科研模块升级，`-Rebuild` 重新打包修改后的后端。默认数据库为 `127.0.0.1:3306/vueworkdb_teach`，用户 `root`，JDK 为 `D:\JDK8`；可传入 `-Database`、`-DbPort`、`-DbUser`、`-JavaHome`。升级前先停止旧后端。
3. 打开 Web：http://127.0.0.1:7789/ 。后端统一前缀：http://127.0.0.1:8880/api/v1/ 。
4. 示例库管理员账号为 `admin`；初始密码见原项目的本地启动说明。升级后重新登录以刷新菜单、权限和会话。

单独迁移也可执行：

```powershell
.\migrate-research.ps1 -Database vueworkdb_teach -DbPort 3306 -DbUser root
```

迁移脚本为 `java-teach/sql/migrations/20261228_research_acceptance.sql`，可重复执行；已包含早期论文补充字段，因此不需再执行旧版论文 ALTER 脚本。其他教学模块仍按 `本地启动.md` 执行各自迁移。

迁移会保留项目与论文数据，首次执行建立 `research_project_backup_20261228`、`research_paper_backup_20261228` 备份表；修正空名称、旧状态和菜单权限。发现重复项目编号时中止，需核对真实业务后人工消除重复。旧记录没有日期、负责人时，编辑保存需补齐。数据库升级含 MySQL DDL，不是可整体回滚的事务；正式库仍应另做完整备份。

## 功能与业务约定

- 项目：编号/名称模糊搜索、类别/状态筛选、开始/结束/创建日期排序、分页、详情、新增、编辑、批量软删除及导出。
- 类别编号：1 国家级、2 省部级、3 横向、4 校级、5 其他。
- 状态：进行中、已结题、延期、终止。
- **预算存储和接口单位统一为元，最多两位小数**。没有将原金额重新解释为万元；Web 和小程序均标明元。
- 负责人关联系统用户，服务端核对用户有效性并生成显示姓名；项目支持附件上传。
- 论文：标题、作者、类别、期刊/会议、发表日期、DOI、可为空的所属项目、PDF 全文、代表性成果、摘要和备注；支持分页、搜索、增删改查。
- 项目详情分页显示关联论文。有关联的未删除论文时拒绝删除项目，先修改论文归属或删除论文。
- 首页四项统计、近 5 年论文趋势、项目类别分布、负责人排名、最近 10 条动态均读取数据库；没有论文的年份补 0。
- 统计在进入首页、重新激活首页或点击刷新时更新。日志异步写入，操作后刷新可能有短暂延迟。

## 角色与权限

科研项目操作分别检查 `research:project:list/add/edit/delete/export`；论文操作分别检查 `research:paper:list/add/edit/delete`。后端执行校验，Web 按相同权限控制操作入口。

迁移只为管理员补全科研菜单，保留其他角色原授权，不自动提升普通账号权限。管理员在角色管理中给研究人员分配所需按钮，给只读角色仅分配项目/论文菜单的查看权限。角色修改后重新登录。项目为角色授权范围内的共享项目；普通用户论文仍沿用现有“仅本人创建记录”范围，管理员可查看全部。首页论文统计和关联论文列表遵循同一范围；没有相应查看权限的统计卡片显示“无权限”。

上传文件沿用项目公开资源存储机制：适用于课堂演示、允许公开分享的项目资料；上传成功后保存表单才建立业务关联。文件上传组件限制 10 MB；论文全文只接受 PDF。取消表单不会自动删除已上传但未关联的文件。

## 接口文档

- [Swagger UI（后端启动后）](http://127.0.0.1:8880/api/v1/swagger-ui/index.html)
- [OpenAPI JSON（后端启动后）](http://127.0.0.1:8880/api/v1/v3/api-docs)
- 在线调试认证头：`Auth-Token`，填写登录响应中的原始 token。

核心接口（以下均加 `/api/v1` 前缀）：

| 方法 | 路径 | 用途 |
| --- | --- | --- |
| GET | `/research/projects/list` | `prjName/prjCode/prjType/prjStatus/pageNum/pageSize/sortBy/sortOrder` |
| GET | `/research/projects/options` | 类别、状态、负责人和关联项目选项 |
| GET | `/research/projects/{id}` | 全部项目详情 |
| GET | `/research/projects/{id}/papers` | 项目关联论文分页 |
| POST | `/research/projects` | 新增项目 |
| PUT | `/research/projects/{id}` | 编辑项目 |
| DELETE | `/research/projects` | JSON 数组形式的项目 ID，如 `[1,2]` |
| GET | `/research/projects/export` | 导出匹配项目，返回下载文件名 |
| GET/POST | `/academic/paper/list`、`/academic/paper` | 论文列表 / 新增 |
| GET/PUT/DELETE | `/academic/paper/{id}` | 论文详情 / 编辑 / 删除 |
| GET | `/research/dashboard` | 实时统计、图表及动态 |
| POST | `/common/upload` | multipart 文件上传 |

项目写入字段延续 `PrjCode/PrjName/PrjType/PrjStatus/LeaderId/StartDate/EndDate/Money/Attachment/PrjDesc/Remark`；日期格式 `yyyy-MM-dd`。项目查询参数为首字母小写。`sortBy` 仅允许 `createTime/startDate/endDate`，`sortOrder` 仅允许 `asc/desc`。论文 JSON 字段使用首字母小写。

## 构建与测试

```powershell
cd vue3-teach
npm ci
npm run build
```

产物输出到 `vue3-teach/dist`。生产环境将其放到 Nginx 静态站点，`/api/v1/` 反向代理到后端，示例见 `deploy/nginx.conf`。

```powershell
$env:JAVA_HOME = 'D:\JDK8'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
cd java-teach
mvn.cmd -Plocal-run -pl ruoyi-admin -am package '-Dtest=ResearchAcceptanceTests,AcademicResourceTests,RestoredDomainTests,ProfileSettingsTests,AttendanceServiceTests,HomeworkRulesTests,HomeworkFilesTests,HomeworkServiceTests,ScoreServiceTests' '-Dsurefire.failIfNoSpecifiedTests=false'
```

`MenuTests` 是依赖数据库的旧集成测试，需配置数据库后单独运行。新增验收测试涵盖只读角色的写入拒绝、论文权限、参数绑定、预算精度、日期校验、重复编号及关联删除保护。

小程序开发环境已更新为 `/api/v1`；生产构建前将 `mini-program-teach/.env.production` 的示例域名替换为实际 HTTPS 域名，微信端还需配置合法服务器域名。

日志、上传及本地构建缓存位于 `.runtime`，不应提交到 Git。

## 公开仓库说明

本仓库采用新的发布历史。初始化 SQL 已去除原用户、联系方式、操作日志及业务记录，仅保留系统配置和公开演示账号 admin / admin123。该密码仅用于课堂演示，部署前必须修改。数据库和 JWT 凭据通过环境变量配置。小程序源码作为普通目录包含在本仓库中。
