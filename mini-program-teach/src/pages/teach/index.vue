<template>
  <view class="page">
    <nav-bar title="教学" />

    <!-- 顶部占位，避免内容被固定导航栏遮挡 -->
    <view :style="{ paddingTop: contentPaddingTop }"></view>

    <!-- 顶部欢迎横幅（类似原“项目名称”一栏） -->
    <view class="hero">
      <view class="hero-left">
        <text class="hero-greeting">{{ greeting }}，老师 👋</text>
        <text class="hero-sub">{{ todayText }} · {{ semester }}</text>
      </view>
      <view class="hero-badge">📚</view>
    </view>

    <!-- 功能宫格 -->
    <view class="section">
      <view class="section-title">教学功能</view>
      <FunctionGrid :items="functions" @tap="handleFunction" />
    </view>

    <!-- 今日课程 -->
    <view class="section">
      <view class="section-title">已录入课程</view>
      <view v-if="courseError" class="course-card card" @click="loadCourses">课程加载失败，点击重试</view>
      <view v-else-if="!courses.length" class="course-card card">{{ coursesLoading ? '正在加载课程…' : '暂无课程，请先在课程管理中新增' }}</view>
      <view class="course-list">
        <view v-for="course in courses" :key="course.name" class="course-card card">
          <view class="course-time">
            <text class="course-time-text">{{ course.time }}</text>
          </view>
          <view class="course-body">
            <text class="course-name">{{ course.name }}</text>
            <text class="course-meta">{{ course.classes }} · {{ course.room }}</text>
          </view>
        </view>
      </view>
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

const semester = computed(() => courses.value[0]?.semester || '教学工作台')

// ============ 教学功能（前端演示，后续对接后端） ============
const functions = [
  { name: '课程管理', icon: 'compose', bg: 'linear-gradient(135deg, #ef9736, #f5a94d)', key: '课程管理' },
  { name: '课程表', icon: 'calendar', bg: 'linear-gradient(135deg, #4d8ef9, #6fb2ff)', key: '课程表' },
  { name: '学生管理', icon: 'staff', bg: 'linear-gradient(135deg, #52c41a, #7ed957)', key: '学生管理' },
  { name: '成绩录入', icon: 'font', bg: 'linear-gradient(135deg, #faad14, #ffd666)', key: '成绩录入' },
  { name: '课堂签到', icon: 'checkbox', bg: 'linear-gradient(135deg, #13c2c2, #5cdbd3)', key: '课堂签到' },
  { name: '作业管理', icon: 'folder-add', bg: 'linear-gradient(135deg, #9254de, #b37feb)', key: '作业管理' },
]

const courses = ref([]), coursesLoading = ref(false), courseError = ref(false)
async function loadCourses() {
  if (!getToken() || coursesLoading.value) return
  coursesLoading.value = true
  try {
    const result = await resourceApi('course').list({ pageNum: 1, pageSize: 5 })
    courses.value = result.data.map(c => ({ name: c.courseName, time: c.schedule || '未排课',
      classes: c.teacherName || '未填写教师', room: c.classroom || '未填写地点', semester: c.semester }))
    courseError.value = false
  } catch { courseError.value = true; courses.value = [] }
  finally { coursesLoading.value = false }
}
onShow(loadCourses)

function handleFunction(item) {
  if (item.key === '作业管理') {
    uni.navigateTo({ url: '/pages/homework/index' })
    return
  }
  if (item.key === '课堂签到') {
    uni.navigateTo({ url: '/pages/attendance/index' })
    return
  }
  if (item.key === '成绩录入') {
    uni.navigateTo({ url: '/pages/score/index' })
    return
  }
  const resources = { '课程管理': 'course', '课程表': 'schedule', '学生管理': 'student' }
  if (resources[item.key]) {
    uni.navigateTo({ url: '/pages/resource/index?type=' + resources[item.key] })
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
  background: linear-gradient(135deg, $primary-color 0%, $primary-color-dark 55%, #c96a1a 100%);
  box-shadow: 0 8rpx 24rpx rgba(239, 151, 54, 0.3);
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

.section-title {
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
  padding: 0 32rpx 16rpx;
}

/* ========== 通用卡片 ========== */
.card {
  background: $bg-color-component;
  border-radius: $border-radius-lg;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  padding: 24rpx 32rpx;
  margin: 0 24rpx 16rpx;
}

/* ========== 今日课程 ========== */
.course-card {
  display: flex;
  align-items: center;
}

.course-time {
  width: 180rpx;
  flex-shrink: 0;
}

.course-time-text {
  font-size: $font-size-base;
  font-weight: 600;
  color: $primary-color;
}

.course-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  border-left: 2rpx solid $border-color-light;
  padding-left: 24rpx;
}

.course-name {
  font-size: $font-size-sm;
  font-weight: 500;
  color: $text-color-primary;
}

.course-meta {
  font-size: $font-size-xs;
  color: $text-color-secondary;
}

.bottom-spacer {
  height: calc(100rpx + env(safe-area-inset-bottom) + 24rpx);
}
</style>
