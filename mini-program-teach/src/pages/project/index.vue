<template>
  <view class="page">
    <nav-bar title="项目管理" :show-back="true" />

    <!-- 固定搜索栏 -->
    <view class="search-bar" :style="{ top: contentPaddingTop }">
      <view class="search-input-wrap">
        <uni-icons type="search" size="18" color="#bfbfbf"></uni-icons>
        <input
          class="search-input"
          v-model="keyword"
          placeholder="按项目名称查询"
          placeholder-class="search-placeholder"
          confirm-type="search"
          :disabled="loading"
          @confirm="handleSearch"
        />
        <view v-if="keyword" class="search-clear" @click="handleClear">
          <uni-icons type="clear" size="16" color="#bfbfbf"></uni-icons>
        </view>
      </view>
      <view class="search-btn" @click="handleSearch">搜索</view>
    </view>

    <!-- 顶部占位（导航栏 + 搜索栏高度） -->
    <view :style="{ height: listTopSpacer }"></view>

    <!-- 结果统计 -->
    <view class="stat-bar">
      <text class="stat-text">共 <text class="stat-num">{{ total }}</text> 个项目</text>
    </view>

    <!-- 项目列表 -->
    <view class="project-list">
      <view
        v-for="item in projects"
        :key="item.Id"
        class="project-card card"
        @click="openDetail(item)"
      >
        <view class="card-header">
          <text class="project-name">{{ item.PrjName || '未命名项目（' + (item.PrjCode || item.Id) + '）' }}</text>
          <view class="project-status" :class="statusClass(item.PrjStatus)">{{ statusLabel(item.PrjStatus) }}</view>
        </view>
        <view class="card-body">
          <view class="info-line">
            <uni-icons type="auth" size="14" color="#8c8c8c"></uni-icons>
            <text class="info-text">编号：{{ item.PrjCode || '-' }}</text>
          </view>
          <view class="info-line">
            <uni-icons type="person" size="14" color="#8c8c8c"></uni-icons>
            <text class="info-text">负责人：{{ item.Manager || '-' }}</text>
          </view>
          <view class="info-line">
            <uni-icons type="calendar" size="14" color="#8c8c8c"></uni-icons>
            <text class="info-text">周期：{{ formatDate(item.StartDate) }} ~ {{ formatDate(item.EndDate) }}</text>
          </view>
        </view>
        <view class="card-footer">
          <text class="footer-money">经费：{{ item.Money != null ? item.Money + ' 元' : '-' }}</text>
          <text class="footer-detail">查看详情 ›</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view v-if="loadError && !loading" class="empty">
        <text class="empty-text">{{ loadError }}</text>
        <button size="mini" @click="loadProjects(projects.length > 0)">重新加载</button>
      </view>
      <view v-else-if="!loading && projects.length === 0" class="empty">
        <uni-icons type="info" size="48" color="#bfbfbf"></uni-icons>
        <text class="empty-text">{{ keyword ? '未找到匹配的项目' : '暂无项目数据' }}</text>
      </view>

      <!-- 加载状态 -->
      <view v-if="loading" class="load-more">
        <text class="load-more-text">加载中...</text>
      </view>
      <view v-else-if="projects.length > 0 && !hasMore" class="load-more">
        <text class="load-more-text">没有更多了</text>
      </view>
    </view>

    <view class="bottom-spacer"></view>

    <!-- 项目详情弹窗 -->
    <view v-if="detailVisible" class="detail-mask" @click="closeDetail">
      <view class="detail-panel" @click.stop>
        <!-- 头部 -->
        <view class="detail-header">
          <text class="detail-title">项目详情</text>
          <view class="detail-close" @click="closeDetail">
            <uni-icons type="closeempty" size="20" color="#8c8c8c"></uni-icons>
          </view>
        </view>

        <scroll-view scroll-y class="detail-body" v-if="current">
          <view class="detail-name">{{ current.PrjName || '未命名项目（' + (current.PrjCode || current.Id) + '）' }}</view>
          <view class="detail-status-row">
            <view class="project-status" :class="statusClass(current.PrjStatus)">{{ statusLabel(current.PrjStatus) }}</view>
            <text class="detail-code">编号：{{ current.PrjCode || '-' }}</text>
          </view>

          <view class="detail-grid">
            <view class="detail-cell">
              <text class="cell-label">项目类型</text>
              <text class="cell-value">{{ ['国家级','省部级','横向','校级','其他'][Number(current.PrjType)-1] || '未分类' }}</text>
            </view>
            <view class="detail-cell">
              <text class="cell-label">负责人</text>
              <text class="cell-value">{{ current.Manager || '-' }}</text>
            </view>
            <view class="detail-cell">
              <text class="cell-label">项目经费</text>
              <text class="cell-value">{{ current.Money != null ? current.Money + ' 元' : '-' }}</text>
            </view>
            <view class="detail-cell">
              <text class="cell-label">开始日期</text>
              <text class="cell-value">{{ formatDate(current.StartDate) }}</text>
            </view>
            <view class="detail-cell">
              <text class="cell-label">结束日期</text>
              <text class="cell-value">{{ formatDate(current.EndDate) }}</text>
            </view>
            <view class="detail-cell">
              <text class="cell-label">创建人</text>
              <text class="cell-value">{{ current.CreateBy || '-' }}</text>
            </view>
          </view>

          <view class="detail-block" v-if="current.PrjDesc">
            <text class="block-label">项目描述</text>
            <text class="block-text">{{ current.PrjDesc }}</text>
          </view>
          <view class="detail-block" v-if="current.Remark">
            <text class="block-label">备注</text>
            <text class="block-text">{{ current.Remark }}</text>
          </view>
          <view class="detail-block">
            <text class="block-label">创建时间</text>
            <text class="block-text">{{ formatDateTime(current.CreateTime) }}</text>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { getProjectList } from '@/common/api/project'
import { useStatusBar } from '@/composables/useStatusBar'

const { contentPaddingTop, statusBarHeight } = useStatusBar()
// 列表顶部占位 = 导航栏(100rpx+状态栏) + 搜索栏(约 120rpx)
const listTopSpacer = `calc(100rpx + ${statusBarHeight}px + 120rpx)`

const PAGE_SIZE = 10

const projects = ref([])
const total = ref(0)
const pageNum = ref(1)
const loading = ref(false)
const loadError = ref('')
const hasMore = ref(true)
const keyword = ref('')

// 详情弹窗
const detailVisible = ref(false)
const current = ref(null)

// ============ 格式化 ============
function formatDate(dateStr) {
  if (!dateStr) return '-'
  return String(dateStr).slice(0, 10)
}

function formatDateTime(dateStr) {
  if (!dateStr) return '-'
  return String(dateStr).slice(0, 16).replace('T', ' ')
}

function statusLabel(status) {
  if (status === null || status === undefined || status === '') return '未填写'
  return { '0': '进行中', '1': '终止' }[String(status)] || String(status)
}

function statusClass(value) {
  const status = statusLabel(value)
  if (status === '未填写') return 'status--unknown'
  if (status === '正常') return 'status--running'
  if (status.includes('在研') || status.includes('进行')) return 'status--running'
  if (status.includes('结题') || status.includes('完成') || status.includes('验收')) return 'status--done'
  return 'status--other'
}

// ============ 列表加载 ============
async function loadProjects(append = false) {
  if (loading.value) return
  if (append && !hasMore.value) return

  loading.value = true
  loadError.value = ''
  const requestedPage = append ? pageNum.value + 1 : 1
  try {
    const params = { pageNum: requestedPage, pageSize: PAGE_SIZE }
    if (keyword.value.trim()) {
      params.PrjName = keyword.value.trim()
    }
    const res = await getProjectList(params)
    const rows = (res && res.data) || []
    total.value = (res && res.total) || 0

    if (append) {
      projects.value = projects.value.concat(rows)
    } else {
      projects.value = rows
    }
    pageNum.value = requestedPage
    hasMore.value = projects.value.length < total.value && rows.length > 0
  } catch (error) {
    loadError.value = error.message || error.errMsg || '项目加载失败，请重试'
  } finally {
    loading.value = false
  }
}

// 首次加载
loadProjects()

// 搜索：回到第一页
function handleSearch() {
  loadProjects()
}

// 清空搜索条件
function handleClear() {
  keyword.value = ''
  handleSearch()
}

// 下拉刷新
onPullDownRefresh(async () => {
  try {
    await loadProjects()
  } finally {
    uni.stopPullDownRefresh()
  }
})

// 上拉加载
onReachBottom(() => {
  if (!hasMore.value || loading.value) return
  loadProjects(true)
})

// ============ 详情弹窗 ============
function openDetail(item) {
  current.value = item
  detailVisible.value = true
}

function closeDetail() {
  detailVisible.value = false
}
</script>

<style lang="scss" scoped>
page {
  padding-top: 0;
}

.page {
  min-height: 100vh;
  background: $bg-color-page;
}

/* ========== 固定搜索栏 ========== */
.search-bar {
  position: fixed;
  left: 0;
  right: 0;
  z-index: 997;
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 12rpx 24rpx;
  background: #ffffff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.search-input-wrap {
  flex: 1;
  height: 72rpx;
  background: $bg-color-page;
  border-radius: $border-radius-round;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 24rpx;
}

.search-input {
  flex: 1;
  font-size: $font-size-sm;
  color: $text-color-primary;
}

.search-placeholder {
  color: $text-color-placeholder;
  font-size: $font-size-sm;
}

.search-clear {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn {
  flex-shrink: 0;
  height: 72rpx;
  padding: 0 32rpx;
  border-radius: $border-radius-round;
  background: $primary-color;
  color: #ffffff;
  font-size: $font-size-sm;
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    opacity: 0.85;
  }
}

/* ========== 统计栏 ========== */
.stat-bar {
  padding: 20rpx 32rpx 8rpx;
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
  padding: 28rpx 32rpx;
  margin: 0 24rpx 16rpx;
}

/* ========== 项目卡片 ========== */
.project-card {
  &:active {
    background: $bg-color-hover;
  }
}

.card-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
  padding-bottom: 18rpx;
  border-bottom: 1rpx solid $border-color-light;
}

.project-name {
  flex: 1;
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
  line-height: 1.4;
}

.project-status {
  flex-shrink: 0;
  font-size: $font-size-xs;
  padding: 6rpx 16rpx;
  border-radius: $border-radius-round;

  &.status--running {
    color: $success-color;
    background: rgba(82, 196, 26, 0.1);
  }

  &.status--done {
    color: #4d8ef9;
    background: rgba(77, 142, 249, 0.1);
  }

  &.status--other {
    color: $warning-color;
    background: rgba(250, 173, 20, 0.1);
  }

  &.status--unknown {
    color: $text-color-disabled;
    background: $bg-color-hover;
  }
}

.card-body {
  padding: 18rpx 0;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.info-line {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.info-text {
  font-size: $font-size-xs;
  color: $text-color-secondary;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 1rpx solid $border-color-light;
}

.footer-money {
  font-size: $font-size-xs;
  color: $primary-color;
  font-weight: 500;
}

.footer-detail {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

/* ========== 空状态 / 加载 ========== */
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

/* ========== 详情弹窗 ========== */
.detail-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.45);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
}

.detail-panel {
  width: 100%;
  max-height: 80vh;
  background: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
  padding-bottom: env(safe-area-inset-bottom);
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $border-color-light;
}

.detail-title {
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
}

.detail-close {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-body {
  padding: 28rpx 32rpx;
  max-height: 65vh;
}

.detail-name {
  font-size: $font-size-lg;
  font-weight: 600;
  color: $text-color-primary;
  line-height: 1.5;
  margin-bottom: 16rpx;
}

.detail-status-row {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 28rpx;
}

.detail-code {
  font-size: $font-size-xs;
  color: $text-color-secondary;
}

.detail-grid {
  display: flex;
  flex-wrap: wrap;
  background: $bg-color-page;
  border-radius: $border-radius-base;
  padding: 8rpx 0;
  margin-bottom: 24rpx;
}

.detail-cell {
  width: 50%;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  padding: 20rpx 28rpx;
  box-sizing: border-box;
}

.cell-label {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

.cell-value {
  font-size: $font-size-sm;
  color: $text-color-primary;
}

.detail-block {
  margin-bottom: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.block-label {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

.block-text {
  font-size: $font-size-sm;
  color: $text-color-secondary;
  line-height: 1.7;
}
</style>
