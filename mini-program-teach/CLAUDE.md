# CLAUDE.md

此文件为 Claude Code (claude.ai/code) 在当前仓库工作时提供指导。

## 构建与开发命令

```bash
npm install                     # 安装依赖
npm run dev:h5                  # H5 开发服务器（开发态，浏览器调试）
npm run build:h5                # H5 生产构建 → dist/build/h5
npm run dev:mp-weixin           # 微信小程序开发（用微信开发者工具打开 dist/dev/mp-weixin）
npm run build:mp-weixin         # 微信小程序生产构建 → dist/build/mp-weixin（最终分发态）
```

项目未配置测试或 lint 命令。

## 架构概览

**技术栈**：uni-app + Vue 3 (Composition API) + Vite 5 + SCSS。编译目标：H5（开发调试用）和微信小程序（最终分发）。

**入口**：`src/main.js` 导出 `createApp()` 工厂函数，返回 Vue SSR app 实例 —— uni-app 的标准启动模式。Vite 配置仅加载 `@dcloudio/vite-plugin-uni` 插件，并设置 `@` 别名指向 `src/`。

**页面路由**：`src/pages.json` 是唯一的路由配置。`pages` 数组顺序声明页面，第一项为首页。无 Vue Router，页面跳转使用 uni-app API（`uni.navigateTo`、`uni.navigateBack`、`uni.reLaunch`）。`easycom` 配置自动注册 `uni-*` 前缀的 uni-ui 组件，页面中使用时无需手动 import。

**平台配置**：`src/manifest.json` 管理各平台配置（微信 appid、H5 地图 SDK key、vueVersion 等）。应用级生命周期（`onLaunch`、`onShow`、`onHide`）在 `src/App.vue` 中以 Options API 定义。

**设计令牌**：`src/uni.scss` 由 uni-app 构建系统自动注入到每个组件的 `<style lang="scss">` 中 —— 其中定义的所有 SCSS 变量全局可用，无需显式 import。

**全局样式**：`src/App.vue` 为 `page` 元素设置了 safe-area 内边距（`env(safe-area-inset-*)`）和渐变背景。使用自定义导航栏（`navigationStyle: "custom"`）的页面必须在非 scoped 的 `<style>` 块中覆盖 `page { padding-top: 0 }` 并自行处理安全区域。

**组件规范**：统一使用 `<script setup>` + `<style lang="scss" scoped>`。`@/` 别名指向 `src/`。

**状态管理**：无 Pinia/Vuex。跨组件通信用 `uni.$emit` / `uni.$on` 全局事件总线。本地持久化用 `uni.getStorageSync` / `uni.setStorageSync`。

**HTTP 请求**：`src/common/utils/request.js` 基于 `uni.request` 的 Promise 封装，提供类 axios 拦截器体验 —— 自动注入 token、响应解包（`{ code, data, message }` → `data`）、401 处理、错误 toast。便捷方法：`get()`、`post()`、`put()`、`del()`、`requestWithLoading()`。

## 样式规范

### 单位与尺寸

- 统一使用 `rpx`（小程序响应式单位，750rpx = 屏幕宽度），物理像素 ≈ rpx / 2
- 卡片圆角 `16rpx`，按钮/标签圆角 `8-12rpx`
- 卡片样式：白色背景 + `box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04)` + 内边距 `24rpx 32rpx`
- 最小触控区域 `96rpx`（≈ 48px，适合手指点击）
- 点击反馈：`:active { transform: scale(0.95) }`

### 颜色

| 用途 | 颜色 | SCSS 变量 |
|------|------|-----------|
| 主题色 | `#ef9736` | `$primary-color` |
| 成功 | `#52c41a` | `$success-color` |
| 警告 | `#faad14` | `$warning-color` |
| 错误 | `#f5222d` | `$error-color` |
| 页面背景 | `#f5f5f5` | `$bg-color-page` |
| 主文字 | `#262626` | `$text-color-primary` |
| 次文字 | `#595959` | `$text-color-secondary` |
| 分割线 | `#f0f0f0` | `$border-color-light` |

> **重要**：在组件 SCSS 中**必须使用变量**引用颜色（如 `$primary-color`），不要硬编码色值。`uni.scss` 中的变量已全局注入，直接使用即可。

### 字号层级

- 主标题 `$font-size-xxl`（48rpx / 24px）
- 页面标题 `$font-size-xl`（40rpx / 20px）
- 导航栏标题 `$font-size-lg`（36rpx / 18px）
- 卡片标题 `$font-size-base`（32rpx / 16px）
- 正文/按钮 `$font-size-sm` ~ `$font-size-base`（28~32rpx）
- 标签/提示 `$font-size-xs`（24rpx / 12px）

### 交互

- 轻提示：使用 `src/common/utils/modal.js` 中的 `msgSuccess()` / `msgError()` / `msgInfo()`，而非直接调用 `uni.showToast`
- 确认框：使用 `confirm(message, title)` 返回 `Promise<boolean>`，而非直接调用 `uni.showModal`
- 加载状态：使用 `src/common/composables/useLoading.js` 中的 `useLoading()` 组合式函数

## Safe Area（异形屏适配）

### 全局配置

`App.vue` 已为 `page` 元素设置全局 safe-area padding：
```css
page {
  padding-top: env(safe-area-inset-top);
  padding-bottom: env(safe-area-inset-bottom);
  padding-left: env(safe-area-inset-left);
  padding-right: env(safe-area-inset-right);
}
```

### 按页面类型处理

| 页面特征 | 处理方式 |
|----------|----------|
| 系统导航栏（`pages.json` 默认） | 无需处理，全局 padding 自动生效 |
| `navigationStyle: "custom"` 自定义导航栏 | 非 scoped 块中覆盖 `page { padding-top: 0 }`，header 元素自行加 `padding-top: calc(x + env(safe-area-inset-top))` |
| 底部 `position: fixed` 元素 | 非 scoped 块中覆盖 `page { padding-bottom: 0 }`，fixed 元素自行加 `padding-bottom: env(safe-area-inset-bottom)`，页面内容底部预留空间 |
| 沉浸式页面（全屏背景） | 非 scoped 块中覆盖 `page { padding: 0 }`，交互元素各自处理 safe-area |

**注意**：覆盖全局 page 样式**必须**使用非 scoped 的 `<style>` 块（不带 `scoped` 属性）。

### 微信小程序胶囊按钮

微信小程序系统胶囊按钮固定在屏幕**右上角**，在自定义导航栏（`navigationStyle: "custom"`）页面中需要特别注意：

- 顶部导航栏右侧**不要放置任何交互元素**，避免与胶囊按钮重叠
- 可通过 `uni.getMenuButtonBoundingClientRect()` 获取胶囊按钮的位置和尺寸，用于计算导航栏元素的安全布局区域
- 胶囊高度通常为 32px，但不同设备存在差异，务必以 API 返回的实际值为准

## 跨平台条件编译

```js
// #ifdef H5         仅 H5 平台
// #ifdef MP-WEIXIN  仅微信小程序
// #ifdef APP-PLUS   仅原生 App
// #ifndef H5        除 H5 外的所有平台
```

## 新增页面

1. 在 `src/pages/<name>/index.vue` 创建 `.vue` 文件
2. 在 `src/pages.json` 的 `pages` 数组中添加 `{ "path": "pages/<name>/index", "style": {...} }`
3. path 相对于 `src/` 目录
4. 如需自定义导航栏，设置 `"navigationStyle": "custom"`，并在页面中按上述 safe-area 规范处理

### Tab 页面（底部导航栏页面）

如果新页面需要出现在底部导航栏，除上述步骤外还需：

1. 在 `src/pages.json` 的 `tabBar.list` 中添加条目（`pagePath`、`text`、`icon`）
2. 页面模板底部引入 CustomTabBar：

```vue
<template>
  <view class="page">
    <!-- 页面内容 -->
    <view class="bottom-spacer"></view>
    <CustomTabBar />
  </view>
</template>

<script setup>
import CustomTabBar from '@/custom-tab-bar/custom-tab-bar.vue'
</script>

<style lang="scss" scoped>
.bottom-spacer {
  height: calc(100rpx + env(safe-area-inset-bottom));
}
</style>
```

3. 如页面有底部 `position: fixed` 元素，需额外处理与 tabBar 的叠加

## 已有公共组件

| 组件 | 路径 | 用途 | Props |
|------|------|------|-------|
| NavBar | `@/components/nav-bar/nav-bar.vue` | 固定顶部导航栏（处理 safe-area + 返回） | `title`, `showBack` |
| CustomTabBar | `@/custom-tab-bar/custom-tab-bar.vue` | 底部导航栏（uni-icons + fixed） | 无（内部管理选中态） |

**注意**：CustomTabBar 需要使用 Options API `setup()`（非 `<script setup>`），且样式**不能**加 `scoped`，否则 uni-icons 图标无法渲染。

## 新增组件

1. 在 `src/components/<name>/` 下创建 `<name>.vue`
2. 按需 import：`import Xxx from '@/components/<name>/<name>.vue'`
3. 使用 `<script setup>` + `<style lang="scss" scoped>` 模式
4. 直接引用 `uni.scss` 中的 SCSS 变量，无需 import

## API 层约定

后端为 `dotnet-teach`（ASP.NET Core，路由不区分大小写，形如 `/post/list?pageNum=1&pageSize=10`），开发环境地址在 `.env.development` 的 `VITE_APP_BASE_API` 配置（当前为 `http://localhost:22020`）。统一响应格式：`{ code: 200, msg: "", data: <payload> }`。拦截器在 `code === 200` 时自动提取 `data` 字段返回，其他 code 值会自动弹出错误提示（取 `msg` 字段）。请求默认携带 `Authorization: Bearer <token>` 头。分页接口返回 `{ total, pageNum, pageSize, data: [...] }`。小程序端 Cookie（Session，验证码依赖）由 request.js 自动维护。

```js
// src/common/api/post.js
import { request, get, post } from '@/common/utils'

export function getPostList(params) {
  return get('/post/list', params)
}

export function createUser(data) {
  return post('/api/users', data)
}

// 静默请求（不自动弹出错误）
const data = await request({ url: '/api/check', showError: false })

// 带 loading 的请求
const data = await requestWithLoading({ url: '/api/users', loadingText: '加载中...' })
```
