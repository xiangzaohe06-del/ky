<template>
  <view class="page">
    <NavBar title="课堂签到" :show-back="true" /><view :style="{ height: contentPaddingTop }"></view>
    <view class="toolbar">
      <view class="row"><input v-model="keyword" class="input grow" placeholder="课程、班级或签到标题" :disabled="loading" confirm-type="search" @confirm="loadList()" /><button size="mini" :disabled="loading" @click="loadList()">搜索</button><button size="mini" :disabled="loading" @click="reset">重置</button></view>
      <view class="row spread gap-top"><picker :range="['全部签到','签到中','已结束','已取消']" :value="stateIndex" :disabled="loading" @change="changeState"><view class="select">{{ ['全部签到','签到中','已结束','已取消'][stateIndex] }} ▾</view></picker><button class="primary" size="mini" :disabled="busy" @click="openPublish">＋ 发布签到</button></view>
      <view class="hint">共 {{ total }} 次签到。到期或提前结束后，未签到学生自动计为缺勤。</view>
    </view>
    <view v-for="item in sessions" :key="item.id" class="card" @click="openTask(item.id)">
      <view class="row spread"><text class="title">{{ item.title }}</text><text class="badge" :class="item.state">{{ attendanceState[item.state] }}</text></view>
      <view class="muted">{{ item.courseName }} · {{ item.className }}</view>
      <view class="muted">开始：{{ attendanceTime(item.startedAt) }}</view>
      <view class="muted">截止：{{ attendanceTime(item.endsAt) }}</view>
      <view class="row spread gap-top"><text>出勤 {{ item.attendedCount }} / 应到 {{ item.expectedCount }}</text><text class="link">查看结果 ›</text></view>
    </view>
    <view v-if="error && !loading" class="empty"><text>{{ error }}</text><button size="mini" @click="loadList(lastAppend)">重新加载</button></view>
    <view v-else-if="loading" class="empty">加载中…</view><view v-else-if="!sessions.length" class="empty">暂无签到，点击“发布签到”开始收集出勤</view>
    <button v-else-if="hasMore" class="more" size="mini" @click="loadList(true)">加载更多</button>
    <view class="empty"><text class="link" @click="openStudent">打开学生签到入口</text></view>

    <view v-if="publishing" class="mask" @click="!busy && (publishing = false)"><view class="panel" @click.stop>
      <view class="row spread panel-head"><text>发布课堂签到</text><button size="mini" :disabled="busy" @click="publishing = false">关闭</button></view>
      <scroll-view scroll-y class="form-body">
        <view v-if="referenceError" class="field"><text class="hint">{{ referenceError }}</text><button size="mini" :disabled="busy" @click="loadReferences">重新加载课程和班级</button></view>
        <view class="field"><text class="label">* 课程</text><picker :range="courses" range-key="courseName" :value="courseIndex" :disabled="busy || !courses.length" @change="chooseCourse"><view class="select">{{ courses[courseIndex] ? courses[courseIndex].courseName : '请先在课程管理中新增课程' }} ▾</view></picker><text class="hint">{{ courses[courseIndex] ? courses[courseIndex].semester : '' }}</text></view>
        <view class="field"><text class="label">* 班级（应到名单为该班在读学生）</text><picker :range="classOptions" :value="classIndex" :disabled="busy || !classes.length" @change="classIndex = Number($event.detail.value)"><view class="select">{{ classOptions[classIndex] || '请先在学生管理中录入班级学生' }} ▾</view></picker></view>
        <view class="field"><text class="label">* 签到标题</text><input v-model="form.title" class="input" maxlength="100" :disabled="busy" placeholder="例如：数据结构第3次课" /></view>
        <view class="field"><text class="label">* 签到总时长（分钟）</text><input v-model="form.duration" class="input" type="number" maxlength="3" :disabled="busy" /><text class="hint">1～120分钟，发布后立即开始。</text></view>
        <view class="field"><text class="label">* 开始多少分钟后记为迟到</text><input v-model="form.lateAfter" class="input" type="number" maxlength="3" :disabled="busy" /><text class="hint">1分钟至总时长；与总时长相同表示不区分迟到。</text></view>
        <view class="field hint">发布后会固定本次应到名单。学生通过签到码或分享链接填写学号姓名，老师可核对并更正出勤。</view>
      </scroll-view>
      <view class="panel-actions"><button class="primary" :disabled="busy || !courses.length || !classes.length" :loading="busy" @click="publish">立即发布</button></view>
    </view></view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { resourceApi } from '@/common/api/academic'
import { listAttendance, attendanceClasses, publishAttendance, attendanceState, attendanceTime } from '@/common/api/attendance'
import { msgInfo } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const keyword = ref(''), stateIndex = ref(0), sessions = ref([]), total = ref(0), page = ref(1), hasMore = ref(false), loading = ref(false), error = ref(''), lastAppend = ref(false)
const publishing = ref(false), busy = ref(false), courses = ref([]), classes = ref([]), courseIndex = ref(0), classIndex = ref(0), referenceError = ref('')
const classOptions = computed(() => classes.value.map(item => item.className + '（' + item.students + '人）'))
const form = ref({ title: '', duration: '10', lateAfter: '5' })
let appliedQuery = {}
async function loadList(append = false) {
  if (loading.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''; lastAppend.value = append
  const next = append ? page.value + 1 : 1
  const query = append ? appliedQuery : { keyword: keyword.value.trim(), state: ['', 'open', 'closed', 'cancelled'][stateIndex.value] }
  try {
    const result = await listAttendance({ ...query, pageNum: next, pageSize: 10 })
    sessions.value = append ? sessions.value.concat(result.data) : result.data
    total.value = result.total; page.value = next; appliedQuery = query; hasMore.value = sessions.value.length < result.total && result.data.length > 0
  } catch (e) { error.value = e.message || '签到加载失败' } finally { loading.value = false }
}
onShow(() => loadList())
onPullDownRefresh(async () => { try { await loadList() } finally { uni.stopPullDownRefresh() } })
onReachBottom(() => loadList(true))
function reset() { keyword.value = ''; stateIndex.value = 0; loadList() }
function changeState(event) { stateIndex.value = Number(event.detail.value); loadList() }
function openTask(id) { uni.navigateTo({ url: '/pages/attendance/detail?id=' + id }) }
function openStudent() { uni.navigateTo({ url: '/pages/checkin/index' }) }
async function loadReferences() {
  if (busy.value) return
  busy.value = true; referenceError.value = ''
  try {
    const collected = []; let next = 1
    while (true) {
      const result = await resourceApi('course').list({ pageNum: next++, pageSize: 100 })
      collected.push(...result.data)
      if (collected.length >= result.total || !result.data.length) break
    }
    courses.value = collected; classes.value = await attendanceClasses(); courseIndex.value = 0; classIndex.value = 0
    if (!form.value.title && courses.value.length) form.value.title = courses.value[0].courseName + '课堂签到'
  } catch (e) { referenceError.value = e.message || '课程班级加载失败' } finally { busy.value = false }
}
function chooseCourse(event) { courseIndex.value = Number(event.detail.value); form.value.title = courses.value[courseIndex.value].courseName + '课堂签到' }
async function openPublish() { if (busy.value) return; publishing.value = true; courses.value = []; classes.value = []; form.value = { title: '', duration: '10', lateAfter: '5' }; await loadReferences() }
async function publish() {
  if (busy.value) return
  const duration = Number(form.value.duration), lateAfter = Number(form.value.lateAfter)
  if (!courses.value[courseIndex.value] || !classes.value[classIndex.value]) { msgInfo('请选择课程和班级'); return }
  if (!form.value.title.trim()) { msgInfo('请填写签到标题'); return }
  if (!Number.isInteger(duration) || duration < 1 || duration > 120 || !Number.isInteger(lateAfter) || lateAfter < 1 || lateAfter > duration) { msgInfo('请检查签到时长和迟到时间'); return }
  busy.value = true
  try {
    const task = await publishAttendance({ courseId: courses.value[courseIndex.value].id, className: classes.value[classIndex.value].className, title: form.value.title.trim(), durationMinutes: duration, lateAfterMinutes: lateAfter })
    publishing.value = false; openTask(task.id)
  } catch { /* 请求已提示 */ } finally { busy.value = false }
}
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 30rpx; }.toolbar { padding: 24rpx; }.row { display: flex; align-items: center; gap: 12rpx; }.spread { justify-content: space-between; }.grow { flex: 1; min-width: 0; }.gap-top { margin-top: 22rpx; }
button { margin: 0; font-size: 25rpx; flex-shrink: 0; }.primary { background: #ef9736; color: white; }.input, .select { box-sizing: border-box; padding: 18rpx; font-size: 26rpx; background: white; border-radius: 12rpx; min-height: 76rpx; }.input { height: 80rpx; }
.card { margin: 0 24rpx 20rpx; background: white; padding: 26rpx; border-radius: 20rpx; font-size: 26rpx; }.title { flex: 1; font-size: 30rpx; font-weight: 600; }.muted { margin-top: 10rpx; font-size: 24rpx; color: #888; }.badge { padding: 6rpx 12rpx; border-radius: 10rpx; font-size: 23rpx; background: #eee; color: #777; }.open { background: #f6ffed; color: #389e0d; }.cancelled { color: #cf1322; background: #fff1f0; }.link { color: #d47c18; }
.hint { display: block; margin-top: 16rpx; font-size: 23rpx; color: #999; line-height: 1.7; }.empty { padding: 35rpx 24rpx; font-size: 26rpx; color: #999; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 20rpx; }.more { margin: 20rpx auto; }
.mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 1100; background: rgba(0,0,0,.4); display: flex; align-items: flex-end; }.panel { width: 100%; background: white; border-radius: 26rpx 26rpx 0 0; padding-bottom: env(safe-area-inset-bottom); }.panel-head { padding: 24rpx; font-size: 30rpx; font-weight: 600; border-bottom: 1rpx solid #eee; }.form-body { height: 60vh; }.field { margin: 24rpx; }.label { display: block; font-size: 26rpx; color: #777; margin-bottom: 12rpx; }.field .input, .field .select { background: #f6f6f6; }.panel-actions { padding: 20rpx 24rpx; border-top: 1rpx solid #eee; }
</style>
