<template>
  <view class="page">
    <nav-bar title="岗位管理" :show-back="true" />

    <!-- 统计栏 -->
    <view class="stat-bar">
      <text class="stat-text">共 <text class="stat-num">{{ total }}</text> 个岗位</text>
    </view>

    <!-- 岗位列表 -->
    <view class="post-list">
      <view v-for="item in posts" :key="item.postId" class="post-card card">
        <view class="post-header">
          <view class="post-name">{{ item.postName || '-' }}</view>
          <view class="post-status" :class="item.status === '0' ? 'is-normal' : 'is-disabled'">
            {{ item.status === '0' ? '正常' : '停用' }}
          </view>
        </view>
        <view class="post-info">
          <view class="info-row">
            <text class="info-label">岗位编码</text>
            <text class="info-value">{{ item.postCode || '-' }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">排序</text>
            <text class="info-value">{{ item.sort ?? '-' }}</text>
          </view>
          <view class="info-row" v-if="item.remark">
            <text class="info-label">描述</text>
            <text class="info-value">{{ item.remark }}</text>
          </view>
          <view class="info-row" v-if="item.create_time">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ formatDate(item.create_time) }}</text>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="!loading && posts.length === 0" class="empty">
        <uni-icons type="info" size="48" color="#bfbfbf"></uni-icons>
        <text class="empty-text">暂无岗位数据</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="load-more">
        <text class="load-more-text">加载中...</text>
      </view>
      <view v-else-if="posts.length > 0 && !hasMore" class="load-more">
        <text class="load-more-text">没有更多了</text>
      </view>
    </view>

    <view class="bottom-spacer"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { getPostList } from '@/common/api/post'
import { requestWithLoading } from '@/common/utils/request'

const PAGE_SIZE = 10

const posts = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const hasMore = ref(true)

// 格式化日期：2026-09-04T10:00:00 → 2026-09-04
function formatDate(dateStr) {
  if (!dateStr) return '-'
  return String(dateStr).slice(0, 10)
}

// 加载岗位列表（append=false 时重置列表）
async function loadPosts(append = false) {
  if (loading.value) return
  if (append && !hasMore.value) return

  loading.value = true
  try {
    const res = await requestWithLoading({
      url: '/system/post/list',
      data: { pageNum: pageNum.value, pageSize: PAGE_SIZE },
      loadingText: append ? '' : '加载中...'
    })
    const rows = (res && res.data) || []
    total.value = (res && res.total) || 0

    if (append) {
      posts.value = posts.value.concat(rows)
    } else {
      posts.value = rows
    }

    // 判断是否还有下一页
    hasMore.value = posts.value.length < total.value && rows.length > 0
  } catch {
    // 错误已在 request 拦截器中处理
  } finally {
    loading.value = false
  }
}

// 首次加载
loadPosts()

// 下拉刷新：回到第一页
onPullDownRefresh(async () => {
  pageNum.value = 1
  hasMore.value = true
  try {
    await loadPosts()
  } finally {
    uni.stopPullDownRefresh()
  }
})

// 上拉加载下一页
onReachBottom(() => {
  if (!hasMore.value || loading.value) return
  pageNum.value += 1
  loadPosts(true)
})
</script>

<style lang="scss" scoped>
/* 自定义导航栏页面需要覆盖全局 padding-top */
page {
  padding-top: 0;
}

.page {
  min-height: 100vh;
  background: $bg-color-page;
}

/* ========== 统计栏 ========== */
.stat-bar {
  padding: calc(100rpx + env(safe-area-inset-top) + 20rpx) 32rpx 8rpx;
}

.stat-text {
  font-size: $font-size-sm;
  color: $text-color-secondary;
}

.stat-num {
  color: $primary-color;
  font-weight: 600;
  font-size: $font-size-base;
}

/* ========== 通用卡片 ========== */
.card {
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  padding: 24rpx 32rpx;
  margin: 0 24rpx 16rpx;
}

/* ========== 岗位卡片 ========== */
.post-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid $border-color-light;
}

.post-name {
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
}

.post-status {
  font-size: $font-size-xs;
  padding: 4rpx 16rpx;
  border-radius: $border-radius-round;

  &.is-normal {
    color: $success-color;
    background: rgba(82, 196, 26, 0.1);
  }

  &.is-disabled {
    color: $text-color-disabled;
    background: $bg-color-hover;
  }
}

.post-info {
  padding-top: 16rpx;
}

.info-row {
  display: flex;
  align-items: baseline;
  margin-bottom: 8rpx;

  &:last-child {
    margin-bottom: 0;
  }
}

.info-label {
  width: 140rpx;
  flex-shrink: 0;
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

.info-value {
  flex: 1;
  font-size: $font-size-sm;
  color: $text-color-secondary;
}

/* ========== 空状态 ========== */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
  gap: 20rpx;
}

.empty-text {
  font-size: $font-size-sm;
  color: $text-color-placeholder;
}

/* ========== 加载状态 ========== */
.load-more {
  display: flex;
  justify-content: center;
  padding: 32rpx 0;
}

.load-more-text {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

.bottom-spacer {
  height: calc(32rpx + env(safe-area-inset-bottom));
}
</style>
