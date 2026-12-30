<template>
  <view class="nav-bar" :style="{ paddingTop: navPaddingTop }">
    <view v-if="showBack" class="nav-back" @click="handleBack">
      <uni-icons type="left" size="22" color="#262626"></uni-icons>
    </view>
    <view v-else class="nav-side-placeholder"></view>
    <view class="nav-title">{{ title }}</view>
    <view class="nav-side-placeholder"></view>
  </view>
</template>

<script setup>
import { useStatusBar } from '@/composables/useStatusBar'

defineProps({
  title: { type: String, default: '' },
  showBack: { type: Boolean, default: false },
})

const { navPaddingTop } = useStatusBar()

function handleBack() {
  uni.navigateBack({ delta: 1 })
}
</script>

<style lang="scss" scoped>
.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 998;
  display: flex;
  align-items: center;
  padding-bottom: 12rpx;
  background-color: #ffffff;
}

.nav-back {
  width: 88rpx;
  height: 88rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.nav-side-placeholder {
  width: 88rpx;
  flex-shrink: 0;
}

.nav-title {
  flex: 1;
  text-align: center;
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-color-primary;
}
</style>
