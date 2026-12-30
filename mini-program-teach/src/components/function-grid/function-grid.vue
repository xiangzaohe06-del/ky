<template>
  <view class="func-grid" :class="{ 'func-grid--cols4': columns === 4 }">
    <view
      v-for="item in items"
      :key="item.name"
      class="grid-item card"
      @click="onTap(item)"
    >
      <view class="grid-icon" :style="{ background: item.bg }">
        <uni-icons :type="item.icon" size="26" color="#ffffff"></uni-icons>
      </view>
      <text class="grid-text">{{ item.name }}</text>
    </view>
  </view>
</template>

<script setup>
/**
 * 功能宫格
 * @prop {Array} items - [{ name, icon, bg }]
 * @prop {number} columns - 每行个数，默认 3
 */
defineProps({
  items: { type: Array, default: () => [] },
  columns: { type: Number, default: 3 }
})

const emit = defineEmits(['tap'])

function onTap(item) {
  emit('tap', item)
}
</script>

<style lang="scss" scoped>
.func-grid {
  display: flex;
  flex-wrap: wrap;
  padding: 0 16rpx;

  .grid-item {
    width: calc(33.33% - 24rpx);
    margin: 0 8rpx 16rpx;
    padding: 28rpx 0 24rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16rpx;

    &:active {
      transform: scale(0.95);
    }
  }

  /* 每行 4 个（科研页） */
  &--cols4 .grid-item {
    width: calc(25% - 16rpx);
    margin: 0 8rpx 16rpx;
    padding: 24rpx 0 20rpx;
  }

  &--cols4 .grid-icon {
    width: 76rpx;
    height: 76rpx;
    border-radius: 18rpx;
  }

  &--cols4 .grid-text {
    font-size: 24rpx;
  }
}

.card {
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.grid-icon {
  width: 84rpx;
  height: 84rpx;
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.grid-text {
  font-size: $font-size-xs;
  color: $text-color-primary;
}
</style>
