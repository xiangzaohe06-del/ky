<template>
  <view class="hw-page">
    <NavBar title="作业详情" :show-back="true" /><view :style="{ height: contentPaddingTop }"></view>
    <view v-if="task" class="hw-card">
      <view class="hw-row hw-spread"><text class="hw-title hw-grow">{{ task.title }}</text><text class="hw-badge">{{ homeworkStates[task.state] }}</text></view>
      <text class="hw-muted">{{ task.courseName }} · {{ task.className }} · {{ task.semester }}</text><text class="hw-muted">截止：{{ homeworkTime(task.dueAt) }} · 满分 {{ task.maxScore }}</text>
      <text class="hw-hint">{{ Number(task.allowLate) === 1 ? '允许逾期补交' : '截止后停止正常收交' }}</text><text class="hw-text">{{ task.description }}</text>
      <view v-for="file in task.attachments" :key="file.id" class="hw-file"><text class="hw-grow">{{ file.name }}</text><button size="mini" @click="download(file)">下载</button></view>
      <text class="hw-code">{{ task.joinCode }}</text><view class="hw-row hw-wrap"><button size="mini" @click="copyCode">复制作业码</button><button size="mini" @click="copyLink">复制学生链接</button><!-- #ifdef MP-WEIXIN --><button size="mini" open-type="share">分享给学生</button><!-- #endif --><button size="mini" @click="openStudent">学生入口</button></view>
      <view v-if="task.state !== 'cancelled'" class="hw-row hw-wrap hw-gap"><button size="mini" :disabled="busy" @click="editing = true">编辑要求/截止时间</button><button v-if="task.state !== 'closed'" size="mini" :disabled="busy" @click="stateAction('close')">关闭收交</button><button v-else size="mini" :disabled="busy" @click="stateAction('reopen')">重新开放</button><button size="mini" :disabled="busy" @click="stateAction('cancel')">取消作业</button></view>
      <text class="hw-hint">关闭收交后，已退回的学生仍可在老师指定的修改时限内重新提交。</text>
    </view>
    <view v-if="task" class="hw-card">
      <view class="hw-stats"><text>应交 {{ stats.expected }}</text><text>已交 {{ stats.submitted }}</text><text>未交 {{ stats.pending }}</text><text>已批 {{ stats.reviewed }}</text><text>退回 {{ stats.returned }}</text><text>逾期提交 {{ stats.late }}</text></view>
      <view class="hw-row hw-gap"><input v-model="keyword" class="hw-input hw-grow" placeholder="姓名或学号" :disabled="loading" confirm-type="search" @confirm="loadDetail()" /><button size="mini" :disabled="loading" @click="loadDetail()">搜索/刷新</button></view>
      <view class="hw-row hw-spread hw-gap"><picker :range="stateLabels" :value="stateIndex" :disabled="loading" @change="changeFilter"><view class="hw-select">{{ stateLabels[stateIndex] }} ▾</view></picker><text class="hw-hint">匹配 {{ total }} 人</text></view>
    </view>
    <view v-for="student in records" :key="student.id" class="hw-card" @click="openWork(student.id)">
      <view class="hw-row hw-spread"><text class="hw-title">{{ student.studentName }}</text><text class="hw-badge">{{ workStates[student.state] }}</text></view><text class="hw-muted">{{ student.studentNo }} · {{ student.className }}</text>
      <text class="hw-muted">{{ student.submittedAt ? '第' + student.version + '版 · ' + homeworkTime(student.submittedAt) : '尚未提交' }}{{ Number(student.isLate) === 1 ? ' · 逾期提交' : '' }}</text>
      <view class="hw-row hw-spread hw-gap"><text>{{ student.score == null ? '未评分' : student.score + '分' }}</text><text class="hw-link">查看/批改 ›</text></view>
    </view>
    <view v-if="error && !loading" class="hw-empty"><text>{{ error }}</text><button size="mini" @click="loadDetail(lastAppend)">重试</button></view><view v-else-if="loading" class="hw-empty">加载中…</view><view v-else-if="task && !records.length" class="hw-empty">暂无匹配记录</view><button v-else-if="hasMore" class="hw-more" size="mini" @click="loadDetail(true)">加载更多</button>
    <HomeworkEditor :visible="editing" :task="task" @close="editing = false" @saved="edited" />

    <view v-if="work" class="hw-mask" @click="!busy && (work = null)"><view class="hw-panel" @click.stop>
      <view class="hw-row hw-spread hw-panel-head"><text>{{ work.studentName }} · {{ workStates[work.state] }}</text><button size="mini" :disabled="busy" @click="work = null">关闭</button></view>
      <scroll-view scroll-y class="hw-panel-body">
        <view class="hw-card"><text class="hw-muted">{{ work.studentNo }} · {{ work.className }}</text><text class="hw-muted">第 {{ work.version }} 版 · {{ work.submittedAt ? homeworkTime(work.submittedAt) : '未提交' }}</text><text class="hw-text">{{ work.content || '无作业正文' }}</text>
          <view v-for="file in work.attachments" :key="file.id" class="hw-file"><text class="hw-grow">{{ file.name }}</text><button size="mini" @click="download(file)">下载</button></view>
          <view v-if="work.state === 'returned'" class="hw-error hw-gap">退回原因：{{ work.returnReason }}；修改截止：{{ homeworkTime(work.returnUntil) }}</view>
          <template v-if="task.state !== 'cancelled'">
            <text class="hw-label">评分（0～{{ task.maxScore }}）</text><input v-model="score" class="hw-input" type="digit" maxlength="6" :disabled="busy" />
            <text class="hw-label">评语 / 退回原因 / 回执重置原因</text><textarea v-model="feedback" class="hw-input hw-textarea" maxlength="2000" :disabled="busy" />
            <view class="hw-row hw-gap"><button class="hw-primary hw-grow" :disabled="busy || !['submitted','reviewed'].includes(work.state)" :loading="busy" @click="grade">保存批改</button></view>
            <text class="hw-label">退回后的修改时限（1～168小时）</text><view class="hw-row"><input v-model="returnHours" class="hw-input hw-grow" type="number" maxlength="3" :disabled="busy" /><button size="mini" :disabled="busy || !work.submittedAt" @click="sendBack">退回修改</button></view>
            <button class="hw-gap" size="mini" :disabled="busy" @click="resetReceipt">核对身份后重置个人回执</button>
          </template>
        </view>
        <view class="hw-card"><text class="hw-title">提交历史</text><view v-for="version in work.versions" :key="version.version" class="hw-history"><text>第 {{ version.version }} 版 · {{ homeworkTime(version.submittedAt) }}</text><text class="hw-text">{{ version.content || '仅附件' }}</text><view v-for="file in version.attachments" :key="file.id" class="hw-file"><text class="hw-grow">{{ file.name }}</text><button size="mini" @click="download(file)">下载</button></view></view><text v-if="!work.versions.length" class="hw-hint">暂无提交</text></view>
        <view class="hw-card"><text class="hw-title">批改记录</text><view v-for="(review, index) in work.reviews" :key="index" class="hw-history"><text>{{ actionLabels[review.action] }} · 第{{ review.version }}版{{ review.score == null ? '' : ' · ' + review.score + '分' }}</text><text class="hw-muted">{{ review.operator }} · {{ homeworkTime(review.createTime) }}</text><text class="hw-text">{{ review.feedback || '无评语' }}</text></view><text v-if="!work.reviews.length" class="hw-hint">暂无批改记录</text></view>
      </scroll-view>
    </view></view>
  </view>
</template>
<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom, onShareAppMessage } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import HomeworkEditor from '@/components/homework-editor/homework-editor.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { homeworkDetail, homeworkWork, reviewHomework, returnHomework, resetHomeworkAccess, changeHomeworkState, downloadHomeworkFile, homeworkStates, workStates, homeworkTime, homeworkShareLink } from '@/common/api/homework'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const task = ref(null), records = ref([]), stats = ref({}), total = ref(0), keyword = ref(''), stateIndex = ref(0), page = ref(1), hasMore = ref(false), loading = ref(false), busy = ref(false), error = ref(''), editing = ref(false), lastAppend = ref(false)
const work = ref(null), score = ref(''), feedback = ref(''), returnHours = ref('48')
const stateLabels = ['全部学生','未提交','待批改','已批改','退回修改'], states = ['', 'pending', 'submitted', 'reviewed', 'returned'], actionLabels = { grade: '评分', return: '退回', reset_access: '重置回执' }
let id, appliedQuery = {}
onLoad(options => { id = Number(options.id); if (Number.isSafeInteger(id) && id > 0) loadDetail(); else error.value = '作业参数无效' })
onPullDownRefresh(async () => { try { await loadDetail() } finally { uni.stopPullDownRefresh() } }); onReachBottom(() => loadDetail(true))
onShareAppMessage(() => ({ title: task.value?.title || '课程作业', path: '/pages/homework-submit/index?code=' + (task.value?.joinCode || '') }))
async function loadDetail(append = false) {
  if (!id || loading.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''; lastAppend.value = append
  const next = append ? page.value + 1 : 1, query = append ? appliedQuery : { keyword: keyword.value.trim(), workState: states[stateIndex.value] }
  try { const result = await homeworkDetail(id, { ...query, pageNum: next, pageSize: 20 }); task.value = result.task; stats.value = result.statistics; records.value = append ? records.value.concat(result.data) : result.data; total.value = result.total; page.value = next; appliedQuery = query; hasMore.value = records.value.length < result.total && result.data.length > 0 }
  catch (e) { error.value = e.message || '作业详情加载失败' } finally { loading.value = false }
}
function changeFilter(event) { stateIndex.value = Number(event.detail.value); loadDetail() }
function edited() { editing.value = false; loadDetail() }
function copyCode() { uni.setClipboardData({ data: task.value.joinCode }) }
function copyLink() { const link = homeworkShareLink(task.value.joinCode); if (link) uni.setClipboardData({ data: link }); else msgInfo('请配置学生网页地址或使用小程序分享') }
function openStudent() { uni.navigateTo({ url: '/pages/homework-submit/index?code=' + task.value.joinCode }) }
async function download(file) { try { await downloadHomeworkFile(file) } catch (e) { msgInfo(e.message || '附件下载失败') } }
async function stateAction(action) {
  if (busy.value) return; busy.value = true
  const messages = { close: '关闭后停止正常收交，已退回学生可在修改时限内重交。是否继续？', reopen: '重新开放该作业的收交？', cancel: '取消后不再接收作业，历史提交保留。是否继续？' }
  try { if (!await confirm(messages[action])) return; await changeHomeworkState(id, action); await loadDetail(); msgSuccess('操作成功') }
  catch { /* 请求已提示 */ } finally { busy.value = false }
}
async function openWork(recordId) {
  if (busy.value) return; busy.value = true
  try { work.value = await homeworkWork(id, recordId); score.value = work.value.score == null ? '' : String(work.value.score); feedback.value = work.value.feedback || work.value.returnReason || ''; returnHours.value = '48' }
  catch { /* 请求已提示 */ } finally { busy.value = false }
}
async function reloadWork() { const recordId = work.value.id; work.value = await homeworkWork(id, recordId); await loadDetail() }
async function grade() {
  if (busy.value) return
  if (!/^\d{1,3}(\.\d{1,2})?$/.test(score.value) || Number(score.value) > Number(task.value.maxScore)) { msgInfo('请填写0至作业满分之间的分数'); return }
  busy.value = true
  try { await reviewHomework(id, work.value.id, { version: work.value.version, score: Number(score.value), feedback: feedback.value.trim() }); await reloadWork(); msgSuccess('批改成功') }
  catch { /* 保留输入 */ } finally { busy.value = false }
}
async function sendBack() {
  if (busy.value) return
  const hours = Number(returnHours.value)
  if (!feedback.value.trim() || !Number.isInteger(hours) || hours < 1 || hours > 168) { msgInfo('请填写退回原因和1～168小时修改时限'); return }
  busy.value = true
  try { if (!await confirm('退回后当前分数将清空，原批改保留在历史中。是否继续？')) return; await returnHomework(id, work.value.id, { version: work.value.version, feedback: feedback.value.trim(), hours }); await reloadWork(); msgSuccess('已退回修改') }
  catch { /* 请求已提示 */ } finally { busy.value = false }
}
async function resetReceipt() {
  if (busy.value) return
  if (!feedback.value.trim()) { msgInfo('请先填写回执重置原因'); return }
  busy.value = true
  try { if (!await confirm('请先核对学生身份。重置后原回执立即失效，学生需重新领取个人回执。是否继续？')) return; await resetHomeworkAccess(id, work.value.id, feedback.value.trim()); await reloadWork(); msgSuccess('回执已重置') }
  catch { /* 请求已提示 */ } finally { busy.value = false }
}
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>@import './homework.scss';</style>
