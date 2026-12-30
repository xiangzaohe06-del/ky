<template>
  <view class="hw-page">
    <NavBar title="学生作业" /><view :style="{ height: contentPaddingTop }"></view>
    <view class="hw-card">
      <text class="hw-title">输入老师发布的作业码</text><view class="hw-row hw-gap"><input v-model="code" class="hw-input hw-grow" maxlength="8" placeholder="8位作业码" :disabled="busy || loading || !!submission" confirm-type="search" @confirm="loadInfo" /><button class="hw-primary" size="mini" :disabled="busy || loading || !!submission" @click="loadInfo">查询</button></view><text class="hw-hint">无需教师账号。首次进入后请保存个人回执码，用于查看自己的作业与批改结果。</text>
    </view>
    <view v-if="error" class="hw-card hw-error">{{ error }}</view><view v-if="loading" class="hw-empty">加载中…</view>
    <view v-if="info" class="hw-card">
      <view class="hw-row hw-spread"><text class="hw-title hw-grow">{{ info.title }}</text><text class="hw-badge">{{ homeworkStates[info.state] }}</text></view><text class="hw-muted">{{ info.courseName }} · {{ info.className }} · {{ info.semester }}</text><text class="hw-muted">截止：{{ homeworkTime(info.dueAt) }} · 满分 {{ info.maxScore }}</text><text class="hw-hint">{{ Number(info.allowLate) === 1 || info.allowLate === true ? '允许逾期补交，提交会标注逾期' : '截止后停止正常收交' }}</text><text class="hw-text">{{ info.description }}</text>
      <template v-if="!submission">
        <text class="hw-label">学号</text><input v-model="studentNo" class="hw-input" maxlength="32" :disabled="busy" />
        <text class="hw-label">姓名</text><input v-model="studentName" class="hw-input" maxlength="64" :disabled="busy" />
        <text class="hw-label">已有个人回执码（换设备或恢复时填写，首次可留空）</text><input v-model="manualReceipt" class="hw-input receipt-input" maxlength="64" :disabled="busy" placeholder="将优先使用手工填写的回执码" />
        <button class="hw-primary hw-gap" :disabled="busy || info.state === 'cancelled'" :loading="busy" @click="unlock">进入我的作业</button><button class="hw-gap" size="mini" :disabled="busy" @click="clearReceipt">老师重置后，清除本机旧回执</button>
      </template>
      <template v-else>
        <view v-for="file in info.attachments" :key="file.id" class="hw-file"><text class="hw-grow">作业附件：{{ file.name }}</text><button size="mini" @click="download(file)">下载</button></view>
      </template>
    </view>
    <view v-if="submission" class="hw-card">
      <view class="hw-row hw-spread"><text class="hw-title">{{ submission.studentName }}</text><text class="hw-badge">{{ workStates[submission.state] }}</text></view><text class="hw-muted">{{ submission.studentNo }} · 第{{ submission.version }}版</text><text v-if="submission.submittedAt" class="hw-muted">最近提交：{{ homeworkTime(submission.submittedAt) }}{{ Number(submission.isLate) === 1 ? '（逾期提交）' : '' }}</text>
      <view v-if="submission.state === 'reviewed'" class="hw-gap"><text class="hw-score">{{ submission.score }} / {{ info.maxScore }} 分</text><text class="hw-text">{{ submission.feedback || '老师未填写评语' }}</text></view>
      <view v-if="submission.state === 'returned'" class="hw-gap"><text class="hw-error">退回原因：{{ submission.returnReason }}</text><text class="hw-muted">允许修改至：{{ homeworkTime(submission.returnUntil) }}</text></view>
      <text class="hw-label">作业正文</text><textarea v-model="content" class="hw-input hw-textarea" maxlength="10000" :disabled="busy || !submission.canSubmit" placeholder="填写作业正文，或上传附件" />
      <text class="hw-label">我的附件（最多5个，每个10MB）</text><view v-for="file in attachments" :key="file.id" class="hw-file"><text class="hw-grow">{{ file.name }}{{ stagedFile(file) ? '（未提交）' : '' }}</text><button size="mini" @click="download(file)">下载</button><button v-if="submission.canSubmit" size="mini" :disabled="busy" @click="removeFile(file)">移除</button></view>
      <button v-if="submission.canSubmit" size="mini" :disabled="busy || attachments.length >= 5" @click="addFile">上传附件</button><text class="hw-hint">支持PDF、Office、文本、图片和ZIP。正文和附件至少填写一项；上传后还需点击提交。</text>
      <button class="hw-primary hw-gap" :disabled="busy || !submission.canSubmit" :loading="busy" @click="submit">{{ submission.canSubmit ? (submission.version ? '更新提交' : '提交作业') : '当前不能修改，请查看截止时间或联系老师' }}</button>
      <view class="hw-row hw-wrap hw-gap"><button size="mini" :disabled="busy" @click="refreshWork">刷新我的作业</button><button size="mini" @click="copyReceipt">复制个人回执码</button><button size="mini" :disabled="busy" @click="switchStudent">切换学生/作业</button></view><text class="hw-hint">回执码已保存在本机，仅供本人查看和修改作业，请妥善保管。丢失时由老师核对身份后重置。</text>
    </view>
    <view class="hw-empty"><text class="hw-link" @click="goTeacher">教师登录 / 管理入口</text></view>
  </view>
</template>
<script setup>
import { ref } from 'vue'
import { onLoad, onShareAppMessage } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { publicHomeworkInfo, accessHomework, submitHomework, chooseHomeworkFile, uploadHomeworkFile, deleteHomeworkFile, downloadHomeworkFile, savedHomeworkReceipt, saveHomeworkReceipt, clearHomeworkReceipt, stagedFile, homeworkStates, workStates, homeworkTime } from '@/common/api/homework'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'
const { contentPaddingTop } = useStatusBar()
const code = ref(''), studentNo = ref(''), studentName = ref(''), manualReceipt = ref(''), receipt = ref(''), info = ref(null), submission = ref(null), content = ref(''), attachments = ref([]), busy = ref(false), loading = ref(false), error = ref('')
let loadedCode = ''
onLoad(options => { if (options.code) { code.value = String(options.code).trim().toUpperCase(); loadInfo() } })
onShareAppMessage(() => ({ title: info.value?.title || '课程作业', path: '/pages/homework-submit/index?code=' + encodeURIComponent(loadedCode) }))
async function loadInfo() {
  if (busy.value || loading.value || submission.value) return
  const value = code.value.trim().toUpperCase()
  if (!/^[23456789ABCDEFGHJKLMNPQRSTUVWXYZ]{8}$/.test(value)) { msgInfo('请填写正确的8位作业码'); return }
  loading.value = true; error.value = ''
  try { info.value = await publicHomeworkInfo(value); loadedCode = value; code.value = value } catch (e) { info.value = null; error.value = e.message || '作业查询失败' } finally { loading.value = false }
}
function applyOwn(result) {
  info.value = result.task; submission.value = result.submission; receipt.value = result.receiptToken
  if (!saveHomeworkReceipt(loadedCode, studentNo.value, receipt.value)) msgInfo('本机无法保存回执，请立即复制并妥善保管')
  content.value = submission.value.content || ''
  const unique = new Map(); for (const file of [...(submission.value.attachments || []), ...(result.stagedFiles || [])]) unique.set(file.id, file)
  attachments.value = Array.from(unique.values())
}
async function unlock() {
  if (busy.value) return
  if (code.value.trim().toUpperCase() !== loadedCode) { msgInfo('作业码已变化，请先查询'); return }
  if (!studentNo.value.trim() || !studentName.value.trim()) { msgInfo('请填写学号和姓名'); return }
  busy.value = true; error.value = ''
  try { applyOwn(await accessHomework({ code: loadedCode, studentNo: studentNo.value.trim(), studentName: studentName.value.trim(), receiptToken: manualReceipt.value.trim() || savedHomeworkReceipt(loadedCode, studentNo.value) })) }
  catch (e) { error.value = e.message || '进入作业失败' } finally { busy.value = false }
}
async function addFile() {
  if (busy.value) return
  try { const file = await chooseHomeworkFile(); if (file.size > 10 * 1024 * 1024) { msgInfo('附件不能超过10MB'); return }; busy.value = true; attachments.value.push(await uploadHomeworkFile(file.path || file.tempFilePath, receipt.value)) }
  catch (e) { if (!String(e.errMsg || '').includes('cancel')) msgInfo(e.message || '附件上传失败') } finally { busy.value = false }
}
async function removeFile(file) {
  if (busy.value) return; busy.value = true
  try { if (stagedFile(file)) await deleteHomeworkFile(file.id, receipt.value); attachments.value = attachments.value.filter(item => item.id !== file.id) }
  catch (e) { msgInfo(e.message || '附件移除失败') } finally { busy.value = false }
}
async function download(file) { try { await downloadHomeworkFile(file, receipt.value) } catch (e) { msgInfo(e.message || '附件下载失败') } }
async function submit() {
  if (busy.value) return
  if (!content.value.trim() && !attachments.value.length) { msgInfo('请填写作业正文或上传附件'); return }
  if (attachments.value.length > 5) { msgInfo('恢复的附件较多，请保留最多5个再提交'); return }
  busy.value = true; error.value = ''
  try { applyOwn(await submitHomework({ receiptToken: receipt.value, content: content.value.trim(), attachments: attachments.value.map(file => file.id), expectedVersion: submission.value.version })); msgSuccess('提交成功') }
  catch (e) { error.value = e.message || '提交失败，输入内容已保留' } finally { busy.value = false }
}
async function refreshWork() {
  if (busy.value) return
  if (!await confirm('刷新会覆盖尚未提交的正文和附件选择，是否继续？')) return
  manualReceipt.value = receipt.value; await unlock()
}
function copyReceipt() { uni.setClipboardData({ data: receipt.value }) }
async function clearReceipt() { if (!await confirm('仅清除本机保存的旧回执；老师未重置时仍需填写原回执码。是否继续？')) return; clearHomeworkReceipt(loadedCode, studentNo.value); manualReceipt.value = ''; msgSuccess('本机旧回执已清除') }
async function switchStudent() {
  if (!await confirm('切换会丢弃当前未提交的正文和附件选择，是否继续？')) return
  submission.value = null; receipt.value = ''; studentNo.value = ''; studentName.value = ''; manualReceipt.value = ''; content.value = ''; attachments.value = []; error.value = ''
}
function goTeacher() { uni.reLaunch({ url: '/pages/login/index' }) }
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>@import '../homework/homework.scss'; .receipt-input { font-size: 23rpx; }</style>
