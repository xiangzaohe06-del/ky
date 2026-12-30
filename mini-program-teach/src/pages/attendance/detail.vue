<template>
  <view class="page">
    <NavBar title="签到详情" :show-back="true" /><view :style="{ height: contentPaddingTop }"></view>
    <view v-if="task" class="card">
      <view class="row spread"><text class="title">{{ task.title }}</text><text class="badge">{{ attendanceState[displayState] }}</text></view>
      <view class="muted">{{ task.courseName }} · {{ task.className }} · {{ task.semester }}</view>
      <text class="code">{{ task.joinCode }}</text>
      <view class="hint">{{ displayState === 'open' ? '剩余 ' + remaining + ' 秒；截止 ' + attendanceTime(task.endsAt) : '截止时间：' + attendanceTime(task.endsAt) }}</view>
      <view class="hint">迟到时间：{{ attendanceTime(task.lateAt) }} 之后</view>
      <view class="row wrap gap-top"><button size="mini" @click="copyCode">复制签到码</button><button size="mini" @click="copyLink">复制学生网页链接</button>
        <!-- #ifdef MP-WEIXIN --><button size="mini" open-type="share">分享给学生</button><!-- #endif -->
        <button size="mini" @click="previewStudent">学生入口</button></view>
      <view class="hint">学生填写学号姓名自助签到，名单仅老师可见。请结合课堂实际核对出勤。</view>
    </view>
    <view v-if="task" class="card">
      <view class="statistics"><text>应到 {{ stats.expected }}</text><text>已签到 {{ stats.present }}</text><text>迟到 {{ stats.late }}</text><text>请假 {{ stats.onLeave }}</text><text>缺勤 {{ stats.absent }}</text><text>未签到 {{ stats.pending }}</text></view>
      <view v-if="displayState === 'cancelled'" class="hint">本次签到已取消，未签到学生不计为缺勤。</view>
      <view class="row gap-top"><button v-if="displayState === 'open'" size="mini" class="primary" :disabled="busy" @click="endTask(false)">提前结束签到</button><button v-if="displayState !== 'cancelled'" size="mini" :disabled="busy" @click="endTask(true)">取消本次签到</button><button size="mini" :disabled="loading || busy" @click="loadDetail()">刷新结果</button></view>
      <view class="row gap-top"><input v-model="keyword" class="input grow" :disabled="loading" placeholder="搜索学号或姓名" confirm-type="search" @confirm="loadDetail()" /><button size="mini" :disabled="loading" @click="loadDetail()">搜索</button></view>
      <view class="row spread gap-top"><picker :range="recordLabels" :value="filterIndex" :disabled="loading" @change="changeFilter"><view class="select">{{ recordLabels[filterIndex] }} ▾</view></picker><text class="hint">匹配 {{ total }} 人</text></view>
    </view>
    <view v-for="student in records" :key="student.id" class="card">
      <view class="row spread"><text class="student-name">{{ student.studentName }}</text><text class="badge" :class="student.status">{{ attendanceStatus[student.status] }}</text></view>
      <view class="muted">{{ student.studentNo }} · {{ student.className }}</view>
      <view class="muted">学生提交时间：{{ student.signedAt ? attendanceTime(student.signedAt) : '未提交' }}</view>
      <view v-if="student.source === 'teacher'" class="hint">教师登记：{{ student.remark }}（{{ attendanceTime(student.updatedAt) }}）</view>
      <button v-if="displayState !== 'cancelled'" class="correction" size="mini" :disabled="busy" @click="openCorrection(student)">登记请假 / 更正出勤</button>
    </view>
    <view v-if="error && !loading" class="empty"><text>{{ error }}</text><button size="mini" @click="loadDetail(lastAppend)">重新加载</button></view>
    <view v-else-if="loading" class="empty">加载中…</view><view v-else-if="task && !records.length" class="empty">暂无匹配学生</view>
    <button v-else-if="hasMore" size="mini" class="more" @click="loadDetail(true)">加载更多</button>
    <view v-if="task" class="empty">仅第一页自动刷新；可随时点击“刷新结果”。</view>
    <view v-if="correcting" class="mask" @click="!busy && (correcting = null)"><view class="panel" @click.stop>
      <view class="title">更正 {{ correcting.studentName }} 的出勤</view>
      <picker :range="['已签到','迟到','请假','缺勤']" :value="correctionIndex" :disabled="busy" @change="correctionIndex = Number($event.detail.value)"><view class="select gap-top">{{ ['已签到','迟到','请假','缺勤'][correctionIndex] }} ▾</view></picker>
      <textarea v-model="correctionRemark" class="input textarea gap-top" maxlength="500" :disabled="busy" placeholder="必填：请假原因或更正说明" />
      <view class="hint">更正会保留操作人、时间和变更记录。</view><view class="row gap-top"><button class="grow" :disabled="busy" @click="correcting = null">取消</button><button class="primary grow" :disabled="busy" :loading="busy" @click="saveCorrection">确认更正</button></view>
    </view></view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow, onHide, onUnload, onPullDownRefresh, onReachBottom, onShareAppMessage } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { attendanceDetail, closeAttendance, cancelAttendance, correctAttendance, attendanceStatus, attendanceState, attendanceShareLink, attendanceTime } from '@/common/api/attendance'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const task = ref(null), stats = ref({}), records = ref([]), total = ref(0), keyword = ref(''), filterIndex = ref(0), page = ref(1), hasMore = ref(false), loading = ref(false), busy = ref(false), error = ref(''), lastAppend = ref(false)
const recordLabels = ['全部出勤','未签到','已签到','迟到','请假','缺勤'], recordValues = ['', 'pending', 'present', 'late', 'leave', 'absent']
const correcting = ref(null), correctionIndex = ref(0), correctionRemark = ref(''), clock = ref(Date.now()), remainingBase = ref(0), observedAt = ref(Date.now())
let id, timer, refreshTicks = 0, appliedQuery = {}
const remaining = computed(() => Math.max(0, remainingBase.value - Math.floor((clock.value - observedAt.value) / 1000)))
const displayState = computed(() => task.value?.state === 'open' && remaining.value === 0 ? 'closed' : task.value?.state)
onLoad(options => { id = Number(options.id); if (!Number.isSafeInteger(id) || id <= 0) error.value = '签到任务参数无效'; else loadDetail() })
function startTimer() {
  stopTimer()
  timer = setInterval(() => {
    clock.value = Date.now()
    if (++refreshTicks % 10 === 0 && id && page.value === 1 && !loading.value && !busy.value && !correcting.value) loadDetail()
  }, 1000)
}
function stopTimer() { if (timer) clearInterval(timer); timer = null }
onShow(startTimer); onHide(stopTimer); onUnload(stopTimer)
onPullDownRefresh(async () => { try { await loadDetail() } finally { uni.stopPullDownRefresh() } })
onReachBottom(() => loadDetail(true))
onShareAppMessage(() => ({ title: task.value ? task.value.courseName + '课堂签到' : '课堂签到', path: '/pages/checkin/index?code=' + (task.value?.joinCode || '') }))
async function loadDetail(append = false) {
  if (!id || loading.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''; lastAppend.value = append
  const next = append ? page.value + 1 : 1
  const query = append ? appliedQuery : { keyword: keyword.value.trim(), recordStatus: recordValues[filterIndex.value] }
  try {
    const result = await attendanceDetail(id, { ...query, pageNum: next, pageSize: 20 })
    task.value = result.session; stats.value = result.statistics; total.value = result.total
    records.value = append ? records.value.concat(result.data) : result.data
    page.value = next; appliedQuery = query; hasMore.value = records.value.length < result.total && result.data.length > 0
    remainingBase.value = Number(task.value.remainingSeconds); observedAt.value = Date.now(); clock.value = Date.now()
  } catch (e) { error.value = e.message || '签到详情加载失败' } finally { loading.value = false }
}
function changeFilter(event) { filterIndex.value = Number(event.detail.value); loadDetail() }
function copyCode() { if (task.value) uni.setClipboardData({ data: task.value.joinCode }) }
function copyLink() { const url = attendanceShareLink(task.value?.joinCode || ''); if (url) uni.setClipboardData({ data: url }); else msgInfo('请先配置学生网页访问地址，或使用小程序分享') }
function previewStudent() { if (task.value) uni.navigateTo({ url: '/pages/checkin/index?code=' + task.value.joinCode }) }
async function endTask(cancel) {
  if (busy.value) return
  busy.value = true
  try {
    if (!await confirm(cancel ? '取消后该任务不再作为有效出勤统计，是否继续？' : '提前结束后，未签到学生将计为缺勤，是否继续？', cancel ? '取消签到' : '结束签到')) return
    await (cancel ? cancelAttendance(id) : closeAttendance(id)); await loadDetail(); msgSuccess(cancel ? '已取消' : '已结束')
  } catch { /* 请求已提示 */ } finally { busy.value = false }
}
function openCorrection(student) { correcting.value = student; correctionIndex.value = 0; correctionRemark.value = '' }
async function saveCorrection() {
  if (busy.value) return
  if (!correctionRemark.value.trim()) { msgInfo('请填写请假原因或更正说明'); return }
  busy.value = true
  try {
    await correctAttendance(id, correcting.value.id, { status: ['present', 'late', 'leave', 'absent'][correctionIndex.value], remark: correctionRemark.value.trim() })
    correcting.value = null; await loadDetail(); msgSuccess('更正成功')
  } catch { /* 请求已提示 */ } finally { busy.value = false }
}
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f5f5; padding: 0 0 30rpx; }.card { margin: 22rpx 24rpx; padding: 26rpx; background: white; border-radius: 20rpx; }.row { display: flex; align-items: center; gap: 12rpx; }.spread { justify-content: space-between; }.grow { flex: 1; min-width: 0; }.wrap { flex-wrap: wrap; }.gap-top { margin-top: 20rpx; }.title { font-size: 31rpx; font-weight: 600; flex: 1; }.student-name { font-size: 29rpx; font-weight: 600; }
button { margin: 0; font-size: 24rpx; }.primary { background: #ef9736; color: white; }.badge { padding: 6rpx 12rpx; font-size: 23rpx; border-radius: 10rpx; color: #777; background: #f5f5f5; }.present { color: #389e0d; background: #f6ffed; }.late { color: #d48806; background: #fffbe6; }.absent { color: #cf1322; background: #fff1f0; }.leave { color: #1677ff; background: #e6f4ff; }
.muted, .hint { display: block; margin-top: 12rpx; color: #888; font-size: 24rpx; line-height: 1.7; }.hint { font-size: 23rpx; }.code { display: block; font-size: 62rpx; letter-spacing: 8rpx; font-weight: 700; text-align: center; margin: 32rpx 0 12rpx; color: #d47c18; }.statistics { display: flex; flex-wrap: wrap; gap: 20rpx 24rpx; font-size: 27rpx; }
.input, .select { box-sizing: border-box; background: #f5f5f5; padding: 18rpx; border-radius: 12rpx; font-size: 26rpx; min-height: 76rpx; }.input { height: 80rpx; }.correction { margin-top: 20rpx; }.empty { padding: 30rpx 24rpx; color: #999; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 20rpx; font-size: 25rpx; }.more { margin: 20rpx auto; }
.mask { position: fixed; top: 0; right: 0; bottom: 0; left: 0; z-index: 1100; display: flex; align-items: center; justify-content: center; background: rgba(0,0,0,.4); }.panel { width: 88%; box-sizing: border-box; border-radius: 24rpx; padding: 30rpx; background: white; }.textarea { width: 100%; height: 180rpx; }
</style>
