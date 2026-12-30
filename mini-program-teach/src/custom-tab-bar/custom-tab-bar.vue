<template>
  <view class="tab-bar">
    <view
      v-for="(tab, index) in tabs"
      :key="tab.path"
      class="tab-item"
      @click="handleSwitch(index)"
    >
      <uni-icons
        :type="current === index ? tab.iconActive : tab.icon"
        size="22"
        :color="current === index ? activeColor : color"
      />
      <text
        class="tab-text"
        :style="{ color: current === index ? activeColor : color }"
      >{{ tab.text }}</text>
    </view>
  </view>
</template>

<script>
import { ref, onMounted } from 'vue'

export default {
  name: 'CustomTabBar',
  setup() {
    const tabs = [
      { path: '/pages/teach/index', text: '教学', icon: 'compose', iconActive: 'compose' },
      { path: '/pages/research/index', text: '科研', icon: 'medal', iconActive: 'medal-filled' },
      { path: '/pages/mine/index', text: '我的', icon: 'person', iconActive: 'person-filled' },
    ]

    const color = '#bfbfbf'
    const activeColor = '#ef9736'
    const current = ref(0)

    function syncCurrent() {
      const pages = getCurrentPages()
      if (pages && pages.length) {
        const route = '/' + pages[pages.length - 1].route
        const idx = tabs.findIndex((t) => t.path === route)
        if (idx !== -1) current.value = idx
      }
    }

    onMounted(() => {
      syncCurrent()
    })

    function handleSwitch(index) {
      if (current.value === index) return
      uni.switchTab({ url: tabs[index].path })
    }

    return { tabs, current, color, activeColor, handleSwitch }
  },
}
</script>

<style lang="scss">
.tab-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  height: calc(100rpx + env(safe-area-inset-bottom));
  padding-bottom: env(safe-area-inset-bottom);
  background: #ffffff;
  box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.04);
  z-index: 999;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4rpx;
}

.tab-text {
  font-size: 20rpx;
  line-height: 1;
}
</style>
