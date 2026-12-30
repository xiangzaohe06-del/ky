<template>
  <view class="page">
    <nav-bar title="科研" />

    <!-- 顶部占位，避免内容被固定导航栏遮挡 -->
    <view :style="{ paddingTop: contentPaddingTop }"></view>

    <!-- 顶部欢迎横幅 -->
    <view class="hero">
      <view class="hero-left">
        <text class="hero-greeting">{{ greeting }}，老师 👋</text>
        <text class="hero-sub">{{ todayText }} · 科研工作台</text>
      </view>
      <view class="hero-badge">🔬</view>
    </view>

    <!-- 功能宫格 -->
    <view class="section">
      <view class="section-title">科研功能</view>
      <FunctionGrid :items="functions" :columns="4" @tap="handleFunction" />
    </view>

    <!-- 我的论文 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title section-title--inline">我的论文</text>
        <text class="section-more" @click="handleFunction({ key: '论文管理' })">全部</text>
      </view>
      <view class="paper-list">
        <view v-if="paperError" class="paper-card card" @click="loadResearch">论文加载失败，点击重试</view>
        <view v-else-if="!papers.length" class="paper-card card" @click="handleFunction({ key: '论文管理' })">{{ papersLoading ? '正在加载论文…' : '暂无论文，点击进入论文管理新增' }}</view>
        <view v-for="paper in papers" :key="paper.id" class="paper-card card" @click="handleFunction({ key: '论文管理' })">
          <view class="paper-tag" :class="paper.tagType">{{ paper.tag }}</view>
          <view class="paper-body">
            <text class="paper-title">{{ paper.title }}</text>
            <text class="paper-meta">{{ paper.journal }} · {{ paper.year }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 在研项目 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title section-title--inline">项目记录</text>
        <text class="section-more" @click="handleFunction({ key: '项目管理' })">全部</text>
      </view>
      <view class="project-list">
        <view v-for="project in projects" :key="project.name" class="project-card card">
          <view class="project-header">
            <text class="project-name">{{ project.name }}</text>
            <text class="project-role">{{ project.role }}</text>
          </view>
          <text class="project-period">{{ project.description }}</text>
          <text class="project-period">{{ project.period }}</text>
        </view>
      </view>
      <view v-if="projectError" class="project-card card" @click="loadResearch">项目加载失败，点击重试</view>
      <view v-else-if="!projects.length" class="project-card card">{{ papersLoading ? '正在加载项目…' : '暂无项目记录' }}</view>
    </view>

    <view class="bottom-spacer"></view>
    <CustomTabBar />
    <AiAssistant />
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import CustomTabBar from '@/custom-tab-bar/custom-tab-bar.vue'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import FunctionGrid from '@/components/function-grid/function-grid.vue'
import AiAssistant from '@/components/ai-assistant/ai-assistant.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { msgInfo } from '@/common/utils/modal'
import { resourceApi } from '@/common/api/academic'
import { getProjectList } from '@/common/api/project'
import { getToken } from '@/common/utils/auth'

const { contentPaddingTop } = useStatusBar()

// ============ 问候语 / 日期 ============
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '凌晨好'
  if (h < 11) return '早上好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const todayText = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()]
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} 星期${week}`
})

// ============ 科研功能（前端演示，后续对接后端） ============
const functions = [
  { name: '项目管理', icon: 'flag', bg: 'linear-gradient(135deg, #ef9736, #f5a94d)', key: '项目管理' },
  { name: '论文管理', icon: 'compose', bg: 'linear-gradient(135deg, #4d8ef9, #6fb2ff)', key: '论文管理' },
  { name: '专利管理', icon: 'medal', bg: 'linear-gradient(135deg, #52c41a, #7ed957)', key: '专利管理' },
  { name: '软著管理', icon: 'auth', bg: 'linear-gradient(135deg, #9254de, #b37feb)', key: '软著管理' },
]

const papers = ref([]), projects = ref([])
const paperError = ref(false), projectError = ref(false), papersLoading = ref(false)
async function loadResearch() {
  if (!getToken() || papersLoading.value) return
  papersLoading.value = true
  await Promise.allSettled([
    resourceApi('paper').list({ pageNum: 1, pageSize: 3 }).then(result => {
      paperError.value = false
      papers.value = result.data.map(p => ({ id: p.id, title: p.paperTitle, journal: p.journal || '未填写期刊',
        year: (p.publishDate || '').slice(0, 4), tag: p.paperModel || '其他', tagType: p.paperModel === 'CSSCI' ? 'cssci' : 'core' }))
    }).catch(() => { paperError.value = true; papers.value = [] }),
    getProjectList({ pageNum: 1, pageSize: 3 }).then(result => {
      projectError.value = false
      projects.value = result.data.map(p => ({ name: p.PrjName || '未命名项目', role: p.Manager || '未填写负责人',
        description: p.PrjDesc || '暂无项目描述', period: `${(p.StartDate || '').slice(0, 10) || '未填写'} ~ ${(p.EndDate || '').slice(0, 10) || '未填写'}` }))
    }).catch(() => { projectError.value = true; projects.value = [] })
  ])
  papersLoading.value = false
}
onShow(loadResearch)

function handleFunction(item) {
  const resources = { '论文管理': 'paper', '专利管理': 'patent', '软著管理': 'copyright' }
  if (resources[item.key]) {
    uni.navigateTo({ url: '/pages/resource/index?type=' + resources[item.key] })
    return
  }
  // 项目管理已对接后端
  if (item.key === '项目管理') {
    uni.navigateTo({ url: '/pages/project/index' })
    return
  }
  msgInfo(`「${item.key}」功能开发中`)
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

/* ========== 顶部欢迎横幅 ========== */
.hero {
  margin: 20rpx 24rpx 8rpx;
  padding: 36rpx 32rpx;
  border-radius: $border-radius-lg;
  background: linear-gradient(135deg, #4d8ef9 0%, #2f6fe0 55%, #1f56c0 100%);
  box-shadow: 0 8rpx 24rpx rgba(77, 142, 249, 0.3);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-left {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.hero-greeting {
  font-size: $font-size-lg;
  font-weight: 600;
  color: #ffffff;
}

.hero-sub {
  font-size: $font-size-xs;
  color: rgba(255, 255, 255, 0.9);
}

.hero-badge {
  font-size: 64rpx;
  line-height: 1;
}

/* ========== 区块 ========== */
.section {
  margin-top: 28rpx;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32rpx 16rpx;
}

.section-title {
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
  padding: 0 32rpx 16rpx;

  &--inline {
    padding: 0;
  }
}

.section-more {
  font-size: $font-size-xs;
  color: $text-color-placeholder;

  &:active {
    color: $primary-color;
  }
}

/* ========== 通用卡片 ========== */
.card {
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  padding: 24rpx 32rpx;
  margin: 0 24rpx 16rpx;
}

/* ========== 论文 ========== */
.paper-card {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
}

.paper-tag {
  flex-shrink: 0;
  font-size: $font-size-xs;
  padding: 6rpx 14rpx;
  border-radius: $border-radius-sm;
  margin-top: 2rpx;

  &.core {
    color: $primary-color;
    background: rgba(239, 151, 54, 0.12);
  }

  &.cssci {
    color: #4d8ef9;
    background: rgba(77, 142, 249, 0.12);
  }
}

.paper-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.paper-title {
  font-size: $font-size-sm;
  font-weight: 500;
  color: $text-color-primary;
  line-height: 1.5;
}

.paper-meta {
  font-size: $font-size-xs;
  color: $text-color-secondary;
}

/* ========== 在研项目 ========== */
.project-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20rpx;
}

.project-name {
  flex: 1;
  font-size: $font-size-sm;
  font-weight: 500;
  color: $text-color-primary;
  line-height: 1.5;
}

.project-role {
  flex-shrink: 0;
  margin-left: 16rpx;
  font-size: $font-size-xs;
  color: $primary-color;
  background: rgba(239, 151, 54, 0.12);
  padding: 4rpx 14rpx;
  border-radius: $border-radius-sm;
}

.project-progress {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.progress-bar {
  flex: 1;
  height: 12rpx;
  background: $bg-color-hover;
  border-radius: $border-radius-round;
  overflow: hidden;
}

.progress-inner {
  height: 100%;
  background: linear-gradient(90deg, $primary-color, $primary-color-light);
  border-radius: $border-radius-round;
}

.progress-text {
  font-size: $font-size-xs;
  color: $text-color-secondary;
  width: 64rpx;
  text-align: right;
}

.project-period {
  font-size: $font-size-xs;
  color: $text-color-placeholder;
}

.bottom-spacer {
  height: calc(100rpx + env(safe-area-inset-bottom) + 24rpx);
}
</style>
