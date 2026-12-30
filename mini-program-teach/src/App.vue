<script>
import { isLoggedIn } from '@/common/utils/auth'

// 不需要登录校验的页面
const PUBLIC_PAGES = ['pages/login/index', 'pages/checkin/index', 'pages/homework-submit/index']

export default {
  onLaunch: function() {
    console.log('App Launch')
  },
  onShow: function(options) {
    // 全局登录守卫：未登录时自动跳转到登录页
    const pages = getCurrentPages()
    const currentPage = pages.length > 0 ? pages[pages.length - 1] : null
    const currentRoute = currentPage ? currentPage.route : ''

    if (!isLoggedIn() && !PUBLIC_PAGES.includes(currentRoute) && !PUBLIC_PAGES.includes(options && options.path)) {
      uni.reLaunch({ url: '/pages/login/index' })
    }
  },
  onHide: function() {
    console.log('App Hide')
  }
}
</script>

<style>
/* 全局样式 */
page {
  background: linear-gradient(to bottom left, #fffaf4 0%, #f5f5f5 35%);
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  min-height: 100vh;
  /* 全局 safe area padding，普通页面自动生效 */
  padding-top: env(safe-area-inset-top);
  padding-bottom: env(safe-area-inset-bottom);
  padding-left: env(safe-area-inset-left);
  padding-right: env(safe-area-inset-right);
}

/* 重置样式 */
view, text {
  box-sizing: border-box;
}

/* 清除默认边距 */
page, view, text, image {
  margin: 0;
  padding: 0;
}
</style>
