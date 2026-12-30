<template>
  <view class="page">
    <NavBar title="学生课堂签到" /><view :style="{ height: contentPaddingTop }"></view>
    <view class="card">
      <text class="title">输入老师发布的签到码</text>
      <view class="row gap-top"><input v-model="code" class="input code grow" maxlength="8" :disabled="busy || loading" placeholder="8位签到码" confirm-type="search" @confirm="loadSession(true)" /><button class="primary" size="mini" :disabled="busy || loading" @click="loadSession(true)">查询签到</button></view>
      <text class="hint">无需教师账号。请本人填写学号和姓名，老师可核对出勤。</text>
    </view>
    <view v-if="error" class="card error">{{ error }}</view>
    <view v-if="loading" class="empty">正在查询…</view>
    <view v-if="task" class="card">
      <text class="title">{{ task.title }}</text><text class="muted">{{ task.courseName }} · {{ task.className }}</text><text class="muted">{{ task.semester }}</text>
      <view class="state" :class="state">{{ attendanceState[state] }}{{ state === 'open' ? ' · 剩余 ' + remaining + ' 秒' : '' }}</view>
      <text class="hint">迟到时间：{{ attendanceTime(task.lateAt) }} 之后</text><text class="hint">截止：{{ attendanceTime(task.endsAt) }}</text>
      <text class="label">学号</text><input v-model="studentNo" class="input" maxlength="32" :disabled="busy" placeholder="填写学生档案中的学号" />
      <text class="label">姓名</text><input v-model="studentName" class="input" maxlength="64" :disabled="busy" placeholder="填写学生档案中的姓名" />
      <button class="primary submit" :disabled="busy || state !== 'open'" :loading="busy" @click="submit">{{ state === 'open' ? '确认签到' : '本次签到已结束或取消' }}</button>
      <text class="hint">仅本次应到名单中的学生可提交；重复提交不会重复计数。</text>
    </view>
    <view v-if="receipt" class="card receipt"><text class="title">{{ receipt.status === 'late' ? '签到成功，已记为迟到' : '签到成功' }}</text><text class="muted">{{ receipt.studentName }} · {{ receipt.studentNo }}</text><text class="muted">{{ attendanceTime(receipt.signedAt) }}</text></view>
    <view class="empty"><text class="link" @click="goTeacher">教师登录 / 管理入口</text></view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow, onHide, onUnload, onShareAppMessage } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { publicAttendanceInfo, submitAttendance, attendanceState, attendanceTime } from '@/common/api/attendance'
import { msgInfo } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const code = ref(''), studentNo = ref(''), studentName = ref(''), task = ref(null), loading = ref(false), busy = ref(false), error = ref(''), receipt = ref(null)
const clock = ref(Date.now()), observedAt = ref(Date.now()), remainingBase = ref(0)
let loadedCode = '', timer, ticks = 0
const remaining = computed(() => Math.max(0, remainingBase.value - Math.floor((clock.value - observedAt.value) / 1000)))
const state = computed(() => task.value?.state === 'open' && remaining.value === 0 ? 'closed' : task.value?.state)
onLoad(options => { if (options.code) { code.value = String(options.code).trim().toUpperCase(); loadSession(true) } })
onShareAppMessage(() => ({ title: task.value ? task.value.courseName + '课堂签到' : '学生课堂签到', path: '/pages/checkin/index?code=' + encodeURIComponent(loadedCode) }))
function stopTimer() { if (timer) clearInterval(timer); timer = null }
onShow(() => {
  stopTimer()
  timer = setInterval(() => { clock.value = Date.now(); if (++ticks % 15 === 0 && loadedCode && code.value.trim().toUpperCase() === loadedCode && !busy.value && !loading.value) loadSession(false) }, 1000)
  if (loadedCode) loadSession(false)
})
onHide(stopTimer); onUnload(stopTimer)
async function loadSession(reset) {
  if (loading.value || busy.value) return
  const value = code.value.trim().toUpperCase()
  if (!/^[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{8}$/.test(value)) { msgInfo('请填写正确的8位签到码'); return }
  loading.value = true; if (reset) { error.value = ''; receipt.value = null }
  try {
    task.value = await publicAttendanceInfo(value); loadedCode = value; code.value = value
    remainingBase.value = Number(task.value.remainingSeconds); observedAt.value = Date.now(); clock.value = Date.now()
  } catch (e) { task.value = null; error.value = e.message || '签到查询失败' } finally { loading.value = false }
}
async function submit() {
  if (busy.value || loading.value) return
  if (code.value.trim().toUpperCase() !== loadedCode) { msgInfo('签到码已变化，请先查询签到'); return }
  if (!studentNo.value.trim() || !studentName.value.trim()) { msgInfo('请填写学号和姓名'); return }
  busy.value = true; error.value = ''
  try { receipt.value = await submitAttendance({ code: loadedCode, studentNo: studentNo.value.trim(), studentName: studentName.value.trim() }) }
  catch (e) { error.value = e.message || '签到失败' }
  finally { busy.value = false; await loadSession(false) }
}
function goTeacher() { uni.reLaunch({ url: '/pages/login/index' }) }
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 30rpx; }.card { margin: 24rpx; padding: 30rpx; background: white; border-radius: 22rpx; }.title { display: block; font-size: 32rpx; font-weight: 600; }.row { display: flex; gap: 14rpx; align-items: center; }.grow { flex: 1; min-width: 0; }.gap-top { margin-top: 26rpx; }
.input { box-sizing: border-box; height: 88rpx; padding: 20rpx; background: #f6f6f6; border-radius: 14rpx; font-size: 28rpx; }.code { font-weight: 600; letter-spacing: 3rpx; }.label { display: block; margin: 28rpx 0 14rpx; font-size: 27rpx; color: #777; }.hint, .muted { display: block; margin-top: 14rpx; font-size: 24rpx; color: #888; line-height: 1.7; }
button { margin: 0; font-size: 27rpx; flex-shrink: 0; }.primary { background: #ef9736; color: white; }.submit { margin-top: 32rpx; }.state { margin-top: 26rpx; color: #888; font-size: 27rpx; }.open { color: #389e0d; }.error { color: #cf1322; font-size: 27rpx; }.receipt { border: 2rpx solid #b7eb8f; }.receipt .title { color: #389e0d; }.empty { padding: 35rpx; text-align: center; color: #999; font-size: 26rpx; }.link { color: #d47c18; }
</style>
