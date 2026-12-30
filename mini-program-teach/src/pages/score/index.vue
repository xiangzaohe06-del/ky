<template>
  <view class="page">
    <NavBar title="成绩录入" :show-back="true" />
    <view :style="{ height: contentPaddingTop }"></view>
    <view class="toolbar">
      <view class="row">
        <input v-model="keyword" class="input grow" placeholder="姓名、学号或课程名称" :disabled="loading" confirm-type="search" @confirm="loadList()" />
        <button size="mini" :disabled="loading" @click="loadList()">搜索</button>
        <button size="mini" :disabled="loading" @click="clearFilters">重置</button>
      </view>
      <view class="row filters">
        <view class="select grow" @click="openSelector('filterCourse')">{{ filterCourse ? filterCourse.courseName : '选择课程筛选' }} ▾</view>
        <picker :range="['全部成绩', '及格', '不及格']" :value="resultIndex" :disabled="loading" @change="changeResult">
          <view class="select">{{ ['全部成绩', '及格', '不及格'][resultIndex] }} ▾</view>
        </picker>
      </view>
      <view class="row filters">
        <input v-model="className" class="input grow" placeholder="完整班级名称" maxlength="100" :disabled="loading" confirm-type="search" @confirm="loadList()" />
        <input v-model="semester" class="input grow" placeholder="学期，如2026-2027-1" maxlength="64" :disabled="loading" confirm-type="search" @confirm="loadList()" />
      </view>
      <view class="stats"><text>记录 {{ total }}</text><text>及格 {{ statistics.passed }}</text><text>不及格 {{ statistics.failed }}</text><text>均分 {{ statistics.average }}</text></view>
      <view class="row actions-top">
        <button class="primary grow" size="mini" :disabled="busy" @click="createSingle">＋ 录入成绩</button>
        <button class="grow" size="mini" :disabled="busy" @click="createBatch">按班级批量录入</button>
      </view>
    </view>
    <view v-for="item in records" :key="item.id" class="card" @click="openDetail(item.id)">
      <view class="row spread"><text class="title">{{ item.studentName }}</text><text class="score" :class="Number(item.totalScore) >= 60 ? 'pass' : 'fail'">{{ item.totalScore }} 分</text></view>
      <view class="muted">{{ item.studentNo }} · {{ item.className }}</view>
      <view class="course">{{ item.courseName }}（{{ item.courseCode }}）</view>
      <view class="muted">{{ item.semester }} · 平时 {{ item.usualScore }} / 期末 {{ item.examScore }}</view>
      <view class="footer">{{ Number(item.totalScore) >= 60 ? '及格' : '不及格' }} · 查看详情 ›</view>
    </view>
    <view v-if="error && !loading" class="empty"><text>{{ error }}</text><button size="mini" @click="loadList(lastAppend)">重新加载</button></view>
    <view v-else-if="loading" class="empty">加载中…</view>
    <view v-else-if="!records.length" class="empty">暂无匹配成绩，可点击“录入成绩”添加</view>
    <button v-else-if="hasMore" class="more" size="mini" @click="loadList(true)">加载更多</button>
    <view v-else class="empty">没有更多了</view>

    <view v-if="mode" class="mask" @click="closePanel">
      <view class="panel" @click.stop>
        <view class="panel-head row spread"><text>{{ mode === 'detail' ? '成绩详情' : mode === 'batch' ? '按班级批量录入' : editingId ? '修改成绩' : '录入成绩' }}</text><button size="mini" :disabled="busy" @click="closePanel">关闭</button></view>
        <scroll-view scroll-y class="panel-body">
          <template v-if="mode === 'detail' && current">
            <view class="field"><text class="label">学生</text><text>{{ current.studentName }} · {{ current.studentNo }}</text><text class="muted block">{{ current.className }}</text></view>
            <view class="field"><text class="label">课程 / 学期</text><text>{{ current.courseName }} · {{ current.semester }}</text></view>
            <view class="field"><text class="label">平时成绩</text><text>{{ current.usualScore }} 分（{{ current.usualWeight }}%）</text></view>
            <view class="field"><text class="label">期末成绩</text><text>{{ current.examScore }} 分（{{ 100 - Number(current.usualWeight) }}%）</text></view>
            <view class="field"><text class="label">总评成绩（60分及格）</text><text class="score" :class="Number(current.totalScore) >= 60 ? 'pass' : 'fail'">{{ current.totalScore }} 分</text></view>
            <view class="field"><text class="label">备注</text><text selectable>{{ current.remark || '无' }}</text></view>
            <view class="field muted">录入人：{{ current.createBy }}<text class="block">更新时间：{{ current.updateTime }}</text></view>
          </template>
          <template v-else>
            <view class="field"><text class="label">* 课程</text><view class="select" @click="!editingId && openSelector(mode === 'batch' ? 'batchCourse' : 'formCourse')">{{ selectedCourse ? selectedCourse.courseName + ' · ' + selectedCourse.semester : '请选择课程' }} {{ editingId ? '' : '▾' }}</view></view>
            <view v-if="mode !== 'batch'" class="field"><text class="label">* 学生</text><view class="select" @click="!editingId && openSelector('formStudent')">{{ selectedStudent ? selectedStudent.studentName + ' · ' + selectedStudent.studentNo : '请选择学生' }} {{ editingId ? '' : '▾' }}</view></view>
            <view class="field"><text class="label">* 平时成绩权重（%）</text><input v-model="form.usualWeight" class="input" type="digit" maxlength="6" :disabled="busy" /><text class="hint">总评 = 平时 × {{ form.usualWeight || '—' }}% ＋ 期末 × {{ examWeight }}%，保留两位小数；60分及格。</text></view>
            <template v-if="mode === 'batch'">
              <view class="field"><text class="label">* 班级（完整名称）</text><view class="row"><input v-model="batchClass" class="input grow" maxlength="100" placeholder="如计科2601班" :disabled="busy" /><button size="mini" :disabled="busy" @click="loadBatchStudents">加载学生</button></view><text class="hint">每批最多100名在读学生。只保存已填写两项成绩的行，空白行跳过；如有重复或错误，整批不保存。</text></view>
              <view v-if="batchRows.length" class="field muted">已加载：{{ loadedBatchClass }}，{{ batchRows.length }}名学生</view>
              <view v-for="student in batchRows" :key="student.id" class="batch-student">
                <text class="student-label">{{ student.studentName }} · {{ student.studentNo }}</text>
                <view class="row"><input v-model="student.usualScore" class="input grow" type="digit" maxlength="6" placeholder="平时0～100" :disabled="busy" /><input v-model="student.examScore" class="input grow" type="digit" maxlength="6" placeholder="期末0～100" :disabled="busy" /><text class="preview">{{ previewTotal(student.usualScore, student.examScore, form.usualWeight) }}</text></view>
              </view>
            </template>
            <template v-else>
              <view class="field"><text class="label">* 平时成绩（0～100）</text><input v-model="form.usualScore" class="input" type="digit" maxlength="6" :disabled="busy" /></view>
              <view class="field"><text class="label">* 期末成绩（0～100）</text><input v-model="form.examScore" class="input" type="digit" maxlength="6" :disabled="busy" /></view>
              <view class="field"><text class="label">预计总评</text><text class="score">{{ previewTotal(form.usualScore, form.examScore, form.usualWeight) }}</text></view>
              <view class="field"><text class="label">备注</text><textarea v-model="form.remark" class="input textarea" maxlength="1000" :disabled="busy" placeholder="选填" /></view>
            </template>
          </template>
          <view class="bottom-space"></view>
        </scroll-view>
        <view class="row panel-actions" v-if="mode === 'detail'"><button class="danger grow" :disabled="busy" @click="removeCurrent">删除</button><button class="primary grow" :disabled="busy" @click="editCurrent">修改成绩</button></view>
        <view class="row panel-actions" v-else><button class="grow" :disabled="busy" @click="closePanel">取消</button><button class="primary grow" :loading="busy" :disabled="busy" @click="save">{{ mode === 'batch' ? '保存已填成绩' : '保存' }}</button></view>
      </view>
    </view>
    <view v-if="selectorTarget" class="mask selector-mask" @click="selectorTarget = ''">
      <view class="panel" @click.stop>
        <view class="panel-head row spread"><text>{{ selectorIsStudent ? '选择学生' : '选择课程' }}</text><button size="mini" @click="selectorTarget = ''">关闭</button></view>
        <view class="row selector-search"><input v-model="selectorKeyword" class="input grow" :disabled="selectorLoading" placeholder="输入名称或编号" confirm-type="search" @confirm="loadOptions()" /><button size="mini" :disabled="selectorLoading" @click="loadOptions()">搜索</button></view>
        <scroll-view scroll-y class="options">
          <view v-for="option in options" :key="option.id" class="option" @click="selectOption(option)"><text>{{ selectorIsStudent ? option.studentName : option.courseName }}</text><text class="muted block">{{ selectorIsStudent ? option.studentNo + ' · ' + option.className : option.courseCode + ' · ' + option.semester }}</text></view>
          <view v-if="selectorError" class="empty"><text>{{ selectorError }}</text><button size="mini" @click="loadOptions()">重试</button></view>
          <view v-else-if="!options.length && !selectorLoading" class="empty">暂无匹配记录，请先在{{ selectorIsStudent ? '学生管理' : '课程管理' }}中新增</view>
          <view v-if="selectorLoading" class="empty">加载中…</view>
          <button v-else-if="selectorMore" size="mini" class="more" @click="loadOptions(true)">加载更多</button>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { resourceApi } from '@/common/api/academic'
import { listScores, getScore, addScore, updateScore, deleteScore, batchScores } from '@/common/api/score'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'

const { contentPaddingTop } = useStatusBar()
const keyword = ref(''), className = ref(''), semester = ref(''), filterCourse = ref(null), resultIndex = ref(0)
const records = ref([]), total = ref(0), statistics = ref({ passed: 0, failed: 0, average: 0 })
const loading = ref(false), error = ref(''), page = ref(1), hasMore = ref(false), lastAppend = ref(false)
let appliedQuery = {}
const busy = ref(false), mode = ref(''), current = ref(null), editingId = ref(null)
const selectedCourse = ref(null), selectedStudent = ref(null), form = ref({ usualWeight: '30', usualScore: '', examScore: '', remark: '' })
const batchClass = ref(''), batchRows = ref([]), loadedBatchClass = ref('')
const selectorTarget = ref(''), selectorKeyword = ref(''), options = ref([]), selectorPage = ref(1), selectorMore = ref(false), selectorLoading = ref(false), selectorError = ref('')
const selectorIsStudent = computed(() => selectorTarget.value === 'formStudent')
let selectorAppliedKeyword = ''
const examWeight = computed(() => { const value = parseScore(form.value.usualWeight); return value === null ? '—' : Number((100 - value).toFixed(2)) })
function parseScore(value) {
  const text = String(value ?? '').trim()
  if (!/^\d{1,3}(\.\d{1,2})?$/.test(text)) return null
  const score = Number(text)
  return score >= 0 && score <= 100 ? score : null
}
function previewTotal(usual, exam, weight) {
  const u = parseScore(usual), e = parseScore(exam), w = parseScore(weight)
  if (u === null || e === null || w === null) return '—'
  const basis = Math.round(w * 100)
  return (Math.round((Math.round(u * 100) * basis + Math.round(e * 100) * (10000 - basis)) / 10000) / 100).toFixed(2)
}
async function loadList(append = false) {
  if (loading.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''; lastAppend.value = append
  const next = append ? page.value + 1 : 1
  const query = append ? appliedQuery : { keyword: keyword.value.trim(), className: className.value.trim(), semester: semester.value.trim(), courseId: filterCourse.value?.id, result: ['', 'pass', 'fail'][resultIndex.value] }
  try {
    const result = await listScores({ ...query, pageNum: next, pageSize: 10 })
    records.value = append ? records.value.concat(result.data) : result.data
    total.value = result.total; statistics.value = result.statistics; page.value = next; appliedQuery = query
    hasMore.value = records.value.length < result.total && result.data.length > 0
  } catch (e) { error.value = e.message || '成绩加载失败' }
  finally { loading.value = false }
}
onLoad(() => loadList())
onPullDownRefresh(async () => { try { await loadList() } finally { uni.stopPullDownRefresh() } })
onReachBottom(() => loadList(true))
function clearFilters() { keyword.value = ''; className.value = ''; semester.value = ''; filterCourse.value = null; resultIndex.value = 0; loadList() }
function changeResult(event) { resultIndex.value = Number(event.detail.value); loadList() }
function closePanel() { if (!busy.value) mode.value = '' }
function resetEditor() { editingId.value = null; selectedStudent.value = null; selectedCourse.value = filterCourse.value; form.value = { usualWeight: '30', usualScore: '', examScore: '', remark: '' } }
function createSingle() { resetEditor(); mode.value = 'edit' }
function createBatch() { resetEditor(); batchClass.value = className.value; batchRows.value = []; loadedBatchClass.value = ''; mode.value = 'batch' }
async function openDetail(id) {
  if (busy.value) return
  busy.value = true
  try { current.value = await getScore(id); mode.value = 'detail' } catch { /* 请求已提示 */ }
  finally { busy.value = false }
}
function editCurrent() {
  const item = current.value
  editingId.value = item.id
  selectedCourse.value = { id: item.courseId, courseName: item.courseName, semester: item.semester }
  selectedStudent.value = { id: item.studentId, studentName: item.studentName, studentNo: item.studentNo }
  form.value = { usualWeight: String(item.usualWeight), usualScore: String(item.usualScore), examScore: String(item.examScore), remark: item.remark || '' }
  mode.value = 'edit'
}
async function openSelector(target) {
  if (busy.value || selectorLoading.value || loading.value) return
  selectorTarget.value = target; selectorKeyword.value = ''; options.value = []; selectorMore.value = false
  await loadOptions()
}
async function loadOptions(append = false) {
  if (selectorLoading.value || !selectorTarget.value) return
  selectorLoading.value = true; selectorError.value = ''
  const target = selectorTarget.value, next = append ? selectorPage.value + 1 : 1
  try {
    const queryKeyword = append ? selectorAppliedKeyword : selectorKeyword.value.trim()
    const result = await resourceApi(target === 'formStudent' ? 'student' : 'course').list({ pageNum: next, pageSize: 20, keyword: queryKeyword })
    if (selectorTarget.value !== target) return
    options.value = append ? options.value.concat(result.data) : result.data
    selectorAppliedKeyword = queryKeyword
    selectorPage.value = next; selectorMore.value = options.value.length < result.total && result.data.length > 0
  } catch (e) { selectorError.value = e.message || '加载失败' }
  finally { selectorLoading.value = false }
}
function selectOption(item) {
  if (selectorTarget.value === 'filterCourse') { filterCourse.value = item; loadList() }
  else if (selectorTarget.value === 'formStudent') selectedStudent.value = item
  else selectedCourse.value = item
  selectorTarget.value = ''
}
async function loadBatchStudents() {
  if (busy.value) return
  if (!batchClass.value.trim()) { msgInfo('请填写完整班级名称'); return }
  busy.value = true
  try {
    if (batchRows.value.length && !await confirm('重新加载会清空当前未保存的成绩，是否继续？')) return
    const result = await resourceApi('student').list({ className: batchClass.value.trim(), status: '在读', pageNum: 1, pageSize: 100 })
    if (result.total > 100) { msgInfo('该班超过100人，请使用单条录入'); return }
    batchRows.value = result.data.map(student => ({ ...student, usualScore: '', examScore: '' }))
    loadedBatchClass.value = batchClass.value.trim()
    if (!result.total) msgInfo('该班暂无可访问的在读学生')
  } catch { /* 请求已提示 */ } finally { busy.value = false }
}
function buildEntry(student, usual, exam) {
  if (parseScore(usual) === null || parseScore(exam) === null) throw new Error(student.studentName + '的平时、期末成绩须为0～100，最多两位小数')
  return { studentId: student.id, courseId: selectedCourse.value.id, usualScore: Number(usual), examScore: Number(exam), usualWeight: Number(form.value.usualWeight), remark: form.value.remark.trim() }
}
async function save() {
  if (busy.value) return
  if (!selectedCourse.value) { msgInfo('请选择课程'); return }
  if (parseScore(form.value.usualWeight) === null) { msgInfo('权重须为0～100，最多两位小数'); return }
  let entries
  try {
    if (mode.value === 'batch') {
      if (loadedBatchClass.value !== batchClass.value.trim()) { msgInfo('班级已变更，请重新加载学生'); return }
      entries = batchRows.value.filter(student => String(student.usualScore).trim() || String(student.examScore).trim()).map(student => buildEntry(student, student.usualScore, student.examScore))
      if (!entries.length) { msgInfo('请先加载学生并填写至少一名学生的两项成绩'); return }
    } else {
      if (!selectedStudent.value) { msgInfo('请选择学生'); return }
      entries = [buildEntry(selectedStudent.value, form.value.usualScore, form.value.examScore)]
    }
  } catch (e) { msgInfo(e.message); return }
  busy.value = true
  try {
    if (mode.value === 'batch') await batchScores(entries)
    else if (editingId.value) await updateScore(editingId.value, entries[0])
    else await addScore(entries[0])
    mode.value = ''; msgSuccess('保存成功'); await loadList()
  } catch { /* 保留未保存内容，便于修改重试 */ }
  finally { busy.value = false }
}
async function removeCurrent() {
  if (busy.value) return
  busy.value = true
  try {
    if (!await confirm('确定删除“' + current.value.studentName + '”的这条课程成绩吗？', '删除确认')) return
    await deleteScore(current.value.id); mode.value = ''; msgSuccess('已删除'); await loadList()
  } catch { /* 请求已提示 */ }
  finally { busy.value = false }
}
</script>

<style>
page { padding-top: 0; }
</style>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 40rpx; }
.toolbar { padding: 24rpx; }.row { display: flex; align-items: center; gap: 12rpx; }.grow { flex: 1; min-width: 0; }.spread { justify-content: space-between; }
button { margin: 0; flex-shrink: 0; font-size: 25rpx; }.primary { background: #ef9736; color: white; }.danger { color: #d4380d; background: #fff2e8; }
.input, .select { box-sizing: border-box; min-height: 76rpx; padding: 18rpx; background: white; border-radius: 12rpx; font-size: 25rpx; }.input { height: 80rpx; }.select { line-height: 1.5; }.filters { margin-top: 14rpx; }
.stats { display: flex; flex-wrap: wrap; gap: 12rpx 24rpx; margin: 24rpx 0; font-size: 25rpx; color: #777; }.actions-top { margin-top: 20rpx; }
.card { margin: 0 24rpx 20rpx; padding: 28rpx; border-radius: 20rpx; background: white; }.title { font-size: 31rpx; font-weight: 600; }.score { font-size: 34rpx; font-weight: 600; color: #ef9736; }.pass { color: #389e0d; }.fail { color: #cf1322; }
.muted { font-size: 24rpx; color: #888; line-height: 1.8; }.block { display: block; }.course { margin: 18rpx 0 8rpx; font-size: 28rpx; }.footer { margin-top: 18rpx; text-align: right; font-size: 24rpx; color: #aaa; }
.empty { display: flex; flex-direction: column; align-items: center; gap: 20rpx; text-align: center; padding: 35rpx 24rpx; color: #999; font-size: 26rpx; }.more { margin: 20rpx auto; }
.mask { position: fixed; top: 0; right: 0; bottom: 0; left: 0; z-index: 1100; background: rgba(0,0,0,.4); display: flex; align-items: flex-end; }.selector-mask { z-index: 1200; }
.panel { width: 100%; background: #fff; border-radius: 26rpx 26rpx 0 0; padding-bottom: env(safe-area-inset-bottom); }.panel-head { padding: 24rpx; font-size: 31rpx; font-weight: 600; border-bottom: 1rpx solid #eee; }.panel-body { height: 60vh; }.panel-actions { padding: 20rpx 24rpx; border-top: 1rpx solid #eee; }
.field { margin: 26rpx; font-size: 28rpx; }.label { display: block; font-size: 25rpx; color: #777; margin-bottom: 14rpx; }.field .input, .field .select { background: #f5f5f5; }.textarea { width: 100%; height: 160rpx; }.hint { display: block; margin-top: 12rpx; color: #999; font-size: 23rpx; line-height: 1.7; }.bottom-space { height: 25rpx; }
.batch-student { padding: 20rpx 24rpx; border-top: 1rpx solid #eee; }.student-label { display: block; margin-bottom: 12rpx; font-size: 25rpx; }.batch-student .input { background: #f5f5f5; }.preview { width: 85rpx; text-align: right; font-size: 25rpx; color: #d47c18; }
.selector-search { padding: 20rpx; background: #f7f7f7; }.options { height: 55vh; }.option { padding: 24rpx; border-bottom: 1rpx solid #eee; font-size: 28rpx; }
</style>
