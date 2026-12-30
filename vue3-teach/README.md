# 科研管理 Web 前端

使用 Vue 3、组合式 API、TypeScript、Vite、Element Plus、Vuex、Axios 和 ECharts，连接本仓库 Spring Boot 后端。

```powershell
npm ci
npm run dev
```

开发地址为 `http://127.0.0.1:7789/`，Vite 将 `/api/v1` 代理到本机 `8880` 端口的后端。生产构建命令 `npm run build`，产物在本目录 `dist`。

科研页面：

- `src/views/research/project`：项目查询、详情、增删改、附件及关联论文。
- `src/views/research/paper`：论文管理、PDF 全文及所属项目。
- `src/views/home`：真实数据库统计、图表及近期动态。

角色菜单由后端返回；数据库升级后重新登录，以加载科研页面和按钮权限。详细启动、数据库迁移、接口文档和 Nginx 配置见仓库根目录 [README](../README.md)。

保留现有前端模板的许可与署名，相关 LICENSE 文件仍适用。
