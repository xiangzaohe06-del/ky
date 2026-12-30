<template>
  <view class="page">
    <nav-bar title="我的" />

    <!-- 用户信息卡片 -->
    <view class="user-card card">
      <view class="avatar">
        <view class="avatar-placeholder">
          <uni-icons type="person-filled" size="36" color="#ffffff"></uni-icons>
        </view>
      </view>
      <view class="user-info">
        <text class="user-name">{{ displayName }}</text>
        <text class="user-role">{{ user ? (user.username || '') : '未登录' }}</text>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-section">
      <view class="menu-item" @click="handleMenuItem('stats')">
        <view class="menu-left">
          <uni-icons type="flag" size="20" color="#595959"></uni-icons>
          <text class="menu-text">数据统计</text>
        </view>
        <uni-icons type="arrowright" size="14" color="#bfbfbf"></uni-icons>
      </view>
      <view class="menu-item" @click="handleMenuItem('post')">
        <view class="menu-left">
          <uni-icons type="wallet" size="20" color="#595959"></uni-icons>
          <text class="menu-text">岗位管理</text>
        </view>
        <uni-icons type="arrowright" size="14" color="#bfbfbf"></uni-icons>
      </view>
      <view class="menu-item" @click="handleMenuItem('settings')">
        <view class="menu-left">
          <uni-icons type="gear" size="20" color="#595959"></uni-icons>
          <text class="menu-text">设置</text>
        </view>
        <uni-icons type="arrowright" size="14" color="#bfbfbf"></uni-icons>
      </view>
      <view class="menu-item" @click="handleMenuItem('about')">
        <view class="menu-left">
          <uni-icons type="info-filled" size="20" color="#595959"></uni-icons>
          <text class="menu-text">关于</text>
        </view>
        <uni-icons type="arrowright" size="14" color="#bfbfbf"></uni-icons>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section">
      <view class="logout-btn" @click="handleLogout">
        <text class="logout-text">退出登录</text>
      </view>
    </view>

    <view class="bottom-spacer"></view>
    <CustomTabBar />
    <AiAssistant />
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import CustomTabBar from '@/custom-tab-bar/custom-tab-bar.vue'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import AiAssistant from '@/components/ai-assistant/ai-assistant.vue'
import { getUser, removeToken } from '@/common/utils/auth'
import { msgSuccess, msgInfo, confirm } from '@/common/utils/modal'

// ============ 用户信息（登录时保存） ============
const user = ref(null)

const displayName = computed(() => {
  if (!user.value) return '未登录'
  return user.value.nickName || user.value.username || '未登录'
})

// ============ 菜单点击 ============
function handleMenuItem(type) {
  const routes = {
    post: '/pages/post/index',
    stats: '/pages/stats/index',
    settings: '/pages/settings/index',
  }
  if (routes[type]) {
    uni.navigateTo({ url: routes[type] })
    return
  }
  const names = { settings: '设置', about: '关于' }
  msgInfo(`「${names[type]}」功能开发中`)
}

// ============ 退出登录 ============
async function handleLogout() {
  const ok = await confirm('确定要退出登录吗？', '提示')
  if (!ok) return

  removeToken()
  try {
    uni.removeStorageSync('app_user')
  } catch (e) {
    // ignore
  }
  msgSuccess('已退出登录')
  setTimeout(() => {
    uni.reLaunch({ url: '/pages/login/index' })
  }, 300)
}

onShow(() => {
  user.value = getUser()
})
</script>

<style lang="scss" scoped>
/* 覆盖全局 padding-top */
page {
  padding-top: 0;
}

.page {
  min-height: 100vh;
  background: $bg-color-page;
}

/* ========== 通用卡片 ========== */
.card {
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  padding: 24rpx 32rpx;
  margin: 0 24rpx 16rpx;
}

/* ========== 用户卡片 ========== */
.user-card {
  display: flex;
  align-items: center;
  margin-top: calc(100rpx + env(safe-area-inset-top) + 25rpx);
  padding: 40rpx 32rpx;
}

.avatar {
  margin-right: 24rpx;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary-color, #f5a94d);
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: $font-size-xl;
  font-weight: 600;
  color: $text-color-primary;
  margin-bottom: 8rpx;
}

.user-role {
  font-size: $font-size-xs;
  color: $text-color-secondary;
}

/* ========== 菜单列表 ========== */
.menu-section {
  margin: 0 24rpx 16rpx;
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  min-height: $min-touch-height;
  box-sizing: border-box;

  & + & {
    border-top: 1rpx solid $border-color-light;
  }

  &:active {
    background: $bg-color-hover;
  }
}

.menu-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.menu-text {
  font-size: $font-size-sm;
  color: $text-color-primary;
}

/* ========== 退出登录 ========== */
.logout-section {
  padding: 48rpx 24rpx 24rpx;
  margin-top: 32rpx;
}

/* ========== 底部留白（避免被 tabBar 遮挡） ========== */
.bottom-spacer {
  height: calc(100rpx + env(safe-area-inset-bottom));
}

.logout-btn {
  height: $min-touch-height;
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    background: $bg-color-hover;
  }
}

.logout-text {
  font-size: $font-size-base;
  color: $error-color;
  font-weight: 500;
}
</style>
