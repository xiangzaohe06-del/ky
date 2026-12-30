/**
 * 状态栏高度 composable
 * 使用 JS 获取 statusBarHeight，比 CSS env(safe-area-inset-top) 更可靠
 */

let _statusBarHeight = null

function getStatusBarHeight() {
  if (_statusBarHeight === null) {
    try {
      const sysInfo = uni.getSystemInfoSync()
      _statusBarHeight = sysInfo.statusBarHeight || 20
    } catch (e) {
      _statusBarHeight = 20
    }
  }
  return _statusBarHeight
}

export function useStatusBar() {
  const sbh = getStatusBarHeight()
  return {
    statusBarHeight: sbh,
    /** nav-bar 的 padding-top（px） */
    navPaddingTop: `${sbh}px`,
    /** 页面内容的 padding-top（100rpx内容高度 + 状态栏高度） */
    contentPaddingTop: `calc(100rpx + ${sbh}px)`,
  }
}
