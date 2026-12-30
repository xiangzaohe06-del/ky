<template>
  <!-- 悬浮按钮（可拖动） -->
  <view
    v-if="!panelVisible"
    class="ai-fab"
    :style="{ left: posX + 'px', top: posY + 'px' }"
    @touchstart="onTouchStart"
    @touchmove.stop.prevent="onTouchMove"
    @touchend="onTouchEnd"
    @click="onFabClick"
  >
    <uni-icons type="chatbubble-filled" size="26" color="#ffffff"></uni-icons>
    <view class="ai-fab-dot"></view>
  </view>

  <!-- 对话面板 -->
  <view v-if="panelVisible" class="ai-panel-mask" @click="closePanel">
    <view class="ai-panel" @click.stop>
      <!-- 头部 -->
      <view class="ai-header">
        <view class="ai-header-left">
          <view class="ai-avatar">🤖</view>
          <view class="ai-title-box">
            <text class="ai-title">AI 助手</text>
            <text class="ai-status">在线 · 前端演示版</text>
          </view>
        </view>
        <view class="ai-close" @click="closePanel">
          <uni-icons type="closeempty" size="20" color="#8c8c8c"></uni-icons>
        </view>
      </view>

      <!-- 消息区 -->
      <scroll-view scroll-y class="ai-messages" :scroll-top="scrollTop" :scroll-with-animation="true">
        <view v-for="(msg, i) in messages" :key="i" class="msg-row" :class="msg.role === 'user' ? 'msg-row--me' : ''">
          <view v-if="msg.role === 'ai'" class="msg-avatar">🤖</view>
          <view class="msg-bubble" :class="msg.role === 'user' ? 'msg-bubble--me' : 'msg-bubble--ai'">
            <text class="msg-text">{{ msg.content }}</text>
          </view>
        </view>
        <!-- 快捷提问 -->
        <view v-if="messages.length <= 1" class="quick-list">
          <view
            v-for="q in quickQuestions"
            :key="q"
            class="quick-item"
            @click="sendMessage(q)"
          >
            <text class="quick-text">{{ q }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- 输入区 -->
      <view class="ai-input-bar">
        <input
          class="ai-input"
          v-model="inputText"
          placeholder="请输入问题，如：帮我写教学大纲"
          confirm-type="send"
          @confirm="handleSend"
        />
        <view class="ai-send" @click="handleSend">
          <uni-icons type="paperplane-filled" size="20" color="#ffffff"></uni-icons>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick } from 'vue'

// ============ 悬浮按钮位置（px）与拖动 ============
const posX = ref(0)
const posY = ref(0)
const FAB_SIZE = 52 // px

let startX = 0
let startY = 0
let originX = 0
let originY = 0
let dragged = false

function initPosition() {
  try {
    const info = uni.getSystemInfoSync()
    posX.value = info.windowWidth - FAB_SIZE - 16
    posY.value = info.windowHeight - FAB_SIZE - 110
  } catch (e) {
    posX.value = 300
    posY.value = 500
  }
}
initPosition()

function onTouchStart(e) {
  const t = e.touches[0]
  startX = t.clientX
  startY = t.clientY
  originX = posX.value
  originY = posY.value
  dragged = false
}

function onTouchMove(e) {
  const t = e.touches[0]
  const dx = t.clientX - startX
  const dy = t.clientY - startY
  if (Math.abs(dx) > 6 || Math.abs(dy) > 6) dragged = true

  try {
    const info = uni.getSystemInfoSync()
    let nx = originX + dx
    let ny = originY + dy
    nx = Math.max(8, Math.min(nx, info.windowWidth - FAB_SIZE - 8))
    ny = Math.max(80, Math.min(ny, info.windowHeight - FAB_SIZE - 16))
    posX.value = nx
    posY.value = ny
  } catch (err) {
    posX.value = originX + dx
    posY.value = originY + dy
  }
}

function onTouchEnd() {
  // 拖动结束不做吸附，保持手指松开位置
}

function onFabClick() {
  if (dragged) return // 拖动时不触发点击
  openPanel()
}

// ============ 对话面板 ============
const panelVisible = ref(false)
const inputText = ref('')
const scrollTop = ref(0)

const messages = ref([
  { role: 'ai', content: '您好！我是教师助手 AI，可以帮您解答教学、科研相关问题。试试下面的快捷提问吧～' }
])

const quickQuestions = [
  '帮我写一份《软件工程》课程教学大纲',
  '论文投稿有哪些注意事项？',
  '如何申报校级科研项目？',
  '课堂互动有哪些好方法？'
]

function openPanel() {
  panelVisible.value = true
}

function closePanel() {
  panelVisible.value = false
}

async function scrollToBottom() {
  await nextTick()
  scrollTop.value = scrollTop.value === 99999 ? 99998 : 99999
}

function handleSend() {
  const text = inputText.value.trim()
  if (!text) return
  sendMessage(text)
  inputText.value = ''
}

function sendMessage(text) {
  messages.value.push({ role: 'user', content: text })
  scrollToBottom()

  // 模拟 AI 回复（前端演示，后续对接后端大模型）
  setTimeout(() => {
    messages.value.push({ role: 'ai', content: mockReply(text) })
    scrollToBottom()
  }, 500)
}

function mockReply(text) {
  if (text.includes('大纲')) {
    return '教学大纲一般包含：课程信息、教学目标、教学内容与学时分配、考核方式、教材与参考资料等部分。需要我按您的课程生成一份完整大纲模板吗？（正式版将对接后端 AI 生成）'
  }
  if (text.includes('论文') || text.includes('投稿')) {
    return '论文投稿建议：1）选择与研究方向匹配的期刊/会议；2）认真阅读投稿指南（格式、字数、参考文献规范）；3）推荐通过官方渠道投稿并保留投稿记录；4）注意一稿多投的学术规范。'
  }
  if (text.includes('项目') || text.includes('申报')) {
    return '科研项目申报流程：关注通知公告 → 选题论证 → 撰写申报书（研究内容、创新点、技术路线、预期成果）→ 单位审核 → 提交。建议提前 2-3 周准备，多请有经验的老师把关。'
  }
  if (text.includes('互动') || text.includes('课堂')) {
    return '课堂互动小技巧：随机提问、小组讨论、随堂测验（签到/投票）、案例分析、翻转课堂展示等，都可以有效提升学生参与度。'
  }
  return `您的问题是「${text}」。当前为前端演示版本，正式接入后端 AI 后，我将为您提供更智能的回答。`
}
</script>

<style lang="scss" scoped>
/* ========== 悬浮按钮 ========== */
.ai-fab {
  position: fixed;
  z-index: 990;
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary-color, $primary-color-dark);
  box-shadow: 0 8rpx 24rpx rgba(239, 151, 54, 0.45);
  display: flex;
  align-items: center;
  justify-content: center;

  &:active {
    transform: scale(0.92);
  }
}

.ai-fab-dot {
  position: absolute;
  top: 10rpx;
  right: 12rpx;
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  background: #f5222d;
  border: 3rpx solid #ffffff;
}

/* ========== 面板遮罩 ========== */
.ai-panel-mask {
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

.ai-panel {
  width: 100%;
  height: 78vh;
  background: #ffffff;
  border-radius: 32rpx 32rpx 0 0;
  display: flex;
  flex-direction: column;
  padding-bottom: env(safe-area-inset-bottom);
}

/* ========== 头部 ========== */
.ai-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid $border-color-light;
}

.ai-header-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.ai-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: rgba(239, 151, 54, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}

.ai-title-box {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.ai-title {
  font-size: $font-size-base;
  font-weight: 600;
  color: $text-color-primary;
}

.ai-status {
  font-size: $font-size-xs;
  color: $success-color;
}

.ai-close {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ========== 消息区 ========== */
.ai-messages {
  flex: 1;
  padding: 24rpx;
  box-sizing: border-box;
}

.msg-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 24rpx;
  gap: 16rpx;

  &--me {
    flex-direction: row-reverse;
  }
}

.msg-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: rgba(239, 151, 54, 0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36rpx;
  flex-shrink: 0;
}

.msg-bubble {
  max-width: 75%;
  padding: 20rpx 24rpx;
  border-radius: 20rpx;

  &--ai {
    background: $bg-color-page;
    border-top-left-radius: 6rpx;
  }

  &--me {
    background: $primary-color;
    border-top-right-radius: 6rpx;
  }
}

.msg-text {
  font-size: $font-size-sm;
  line-height: 1.6;
  color: $text-color-primary;
}

.msg-bubble--me .msg-text {
  color: #ffffff;
}

/* ========== 快捷提问 ========== */
.quick-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-top: 8rpx;
}

.quick-item {
  align-self: flex-start;
  background: rgba(239, 151, 54, 0.08);
  border: 1rpx solid rgba(239, 151, 54, 0.35);
  border-radius: $border-radius-round;
  padding: 14rpx 28rpx;

  &:active {
    background: rgba(239, 151, 54, 0.18);
  }
}

.quick-text {
  font-size: $font-size-xs;
  color: $primary-color-dark;
}

/* ========== 输入区 ========== */
.ai-input-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx 24rpx 24rpx;
  border-top: 1rpx solid $border-color-light;
}

.ai-input {
  flex: 1;
  height: 80rpx;
  background: $bg-color-page;
  border-radius: $border-radius-round;
  padding: 0 28rpx;
  font-size: $font-size-sm;
}

.ai-send {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, $primary-color, $primary-color-dark);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  &:active {
    opacity: 0.85;
  }
}
</style>
