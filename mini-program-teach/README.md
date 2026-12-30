# EPCM App

跨平台移动应用，基于 uni-app + Vue 3 构建，编译为 H5（日常开发调试用）和微信小程序（最终分发）。

## 技术栈

uni-app · Vue 3 (Composition API) · Vite 5 · SCSS · uni-ui

## 快速开始

```bash
npm install            # 安装依赖
npm run dev:h5         # H5 开发服务器（浏览器调试）
npm run dev:mp-weixin  # 微信小程序开发
```

### 当前项目的本地微信调试

1. 在仓库根目录运行 `start-project.ps1`，启动 Java 后端。
2. 在 `mini-program-teach` 目录运行 `npm run dev:mp-weixin`，保持终端运行以持续编译。
3. 在微信开发者工具中导入 **`mini-program-teach/dist/dev/mp-weixin`**，不要导入源码根目录。

开发环境 API 已指向 `http://127.0.0.1:8880`，登录、岗位和项目接口适配当前 Java 后端，鉴权头为 `Auth-Token`。验证码返回顶层字段，普通业务接口返回 `data`。

- 公开演示初始化账号为 `admin`，演示密码为 `admin123`。仅用于本地课堂演示，实际部署前请修改。

上述地址适用于本机开发者工具模拟器；手机真机调试时，需将开发环境 API 改为手机可访问的电脑局域网地址。

## 环境配置

通过 `.env.development` / `.env.production` 管理不同环境的后端 API 地址：

```bash
# .env.development
VITE_APP_TITLE=EPCM
VITE_APP_BASE_API=/api

# .env.production
VITE_APP_TITLE=EPCM
VITE_APP_BASE_API=https://api.example.com
```

## 从模板开始新项目

1. 修改 **`package.json`** — `name`、`description`
2. 修改 **`src/manifest.json`** — `name`、`appid`、`mp-weixin.appid`
3. 修改 **`index.html`** — `<title>`
4. 修改 **环境变量** — `.env.*` 中的 API 地址
5. 替换 **主题色**（可选）— `src/uni.scss` 中的 `$primary-color`
6. 修改 **导航栏标题** — `src/pages.json` 中 `globalStyle.navigationBarTitleText`
7. 删除 **示例内容** — `src/pages/index/index.vue` 中的演示代码

## 主题

- **主题色**：橙色 `#ef9736`
- **触控区域**：最小 48px
- **尺寸单位**：rpx（750rpx = 屏幕宽度）
