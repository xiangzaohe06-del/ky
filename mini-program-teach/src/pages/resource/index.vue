<template>
  <view class="page">
    <NavBar :title="meta.title || '资料管理'" :show-back="true" />
    <view :style="{ height: contentPaddingTop }"></view>
    <view class="toolbar">
      <view class="search-row">
        <input v-model="keyword" class="search" :placeholder="isStudent ? '搜索姓名、学号、班级或专业' : '搜索名称、编号、作者等'" :disabled="loading" confirm-type="search" @confirm="loadList()" />
        <button size="mini" :disabled="loading || !ready" @click="loadList()">搜索</button>
        <button v-if="keyword || studentClass || studentGrade || studentStatus" size="mini" :disabled="loading" @click="clearSearch">清空</button>
      </view>
      <view v-if="isStudent" class="student-filters">
        <input v-model="studentClass" class="search" placeholder="班级（完整名称）" maxlength="100" :disabled="loading" confirm-type="search" @confirm="loadList()" />
        <input v-model="studentGrade" class="search" placeholder="年级，如2026" type="number" maxlength="4" :disabled="loading" confirm-type="search" @confirm="loadList()" />
        <picker :range="studentStatusOptions" :value="studentStatusOptions.indexOf(studentStatus) < 0 ? 0 : studentStatusOptions.indexOf(studentStatus)" :disabled="loading" @change="changeStudentStatus">
          <view class="filter-select">{{ studentStatus || '全部学籍状态' }} ▾</view>
        </picker>
      </view>
      <view class="heading">
        <text>共 {{ total }} {{ isStudent ? '名学生' : '条记录' }}</text>
        <button class="primary" size="mini" :disabled="!ready || busy" @click="openCreate">＋ {{ isStudent ? '新增学生' : '新增' }}</button>
      </view>
    </view>
    <view v-for="item in records" :key="item.id" class="card" @click="openDetail(item.id)">
      <view class="card-heading">
        <text class="title">{{ item[meta.titleKey] || '未填写名称' }}</text>
        <text class="tag">{{ badge(item) }}</text>
      </view>
      <view v-for="field in summaryFields" :key="field.key" class="summary">
        {{ field.label }}：{{ display(field, item[field.key]) }}
      </view>
      <view class="card-footer">查看详情与管理 ›</view>
    </view>
    <view v-if="error && !loading" class="empty">
      <text>{{ error }}</text><button size="mini" @click="retry">重新加载</button>
    </view>
    <view v-else-if="!loading && ready && !records.length" class="empty">
      <text>{{ keyword || studentClass || studentGrade || studentStatus ? '未找到匹配记录，请清空搜索条件' : isStudent ? '暂无学生，点击右上角新增学生' : '暂无记录，点击右上角新增' }}</text>
    </view>
    <view v-if="loading" class="empty">正在加载...</view>
    <button v-else-if="hasMore && records.length && !error" class="more" size="mini" @click="loadList(true)">加载更多</button>
    <view v-else-if="records.length && !error" class="empty">没有更多了</view>

    <view v-if="mode" class="mask" @click="closePanel">
      <view class="panel" @click.stop>
        <view class="panel-heading">
          <text>{{ mode === 'detail' ? '详情' : (editingId ? '编辑记录' : '新增记录') }}</text>
          <button size="mini" :disabled="busy" @click="closePanel">关闭</button>
        </view>
        <scroll-view scroll-y class="panel-body">
          <template v-if="mode === 'detail' && current">
            <view v-for="field in meta.fields" :key="field.key" class="field">
              <text class="label">{{ field.label }}</text>
              <text class="value" selectable>{{ display(field, current[field.key]) }}</text>
              <button v-if="field.type === 'file' && current[field.key]" size="mini" @click="previewFile(current[field.key])">预览课表文件</button>
            </view>
            <view class="audit">录入人：{{ current.createBy || '未填写' }}
              <text>创建时间：{{ current.createTime || '未填写' }}</text>
              <text>更新时间：{{ current.updateTime || '未填写' }}</text>
            </view>
          </template>
          <template v-else>
            <view v-for="field in meta.fields" :key="field.key" class="field">
              <text class="label"><text v-if="field.required" class="required">* </text>{{ field.label }}</text>
              <picker v-if="field.type === 'select'" :range="optionLabels(field)" :value="optionIndex(field)" :disabled="busy" @change="form[field.key] = field.options[Number($event.detail.value)]">
                <view class="input">{{ form[field.key] !== '' ? display(field, form[field.key]) : '请选择' }} <text class="arrow">›</text></view>
              </picker>
              <view v-else-if="field.type === 'date'" class="date-row">
                <picker mode="date" :value="form[field.key] || today" :disabled="busy" @change="form[field.key] = $event.detail.value">
                  <view class="input">{{ form[field.key] || '请选择日期' }}</view>
                </picker>
                <button v-if="form[field.key] && !field.required" size="mini" :disabled="busy" @click="form[field.key] = ''">清除</button>
              </view>
              <textarea v-else-if="field.type === 'textarea'" v-model="form[field.key]" class="input textarea" :maxlength="field.maxLength" :disabled="busy" placeholder="请输入" />
              <view v-else-if="field.type === 'file'">
                <text class="file-name">{{ form.fileName || '未选择文件' }}</text>
                <button size="mini" :disabled="busy" @click="chooseFile">上传课表文件</button>
                <text class="hint">支持图片、PDF、Word、Excel，最大 10MB</text>
              </view>
              <input v-else v-model="form[field.key]" class="input" :type="field.type === 'decimal' ? 'digit' : field.type === 'number' ? 'number' : 'text'" :maxlength="field.maxLength || 12" :disabled="busy" placeholder="请输入" />
            </view>
          </template>
          <view class="panel-spacer"></view>
        </scroll-view>
        <view class="actions" v-if="mode === 'detail'">
          <button class="danger" :disabled="busy" @click="removeCurrent">删除</button>
          <button class="primary" :disabled="busy" @click="editCurrent">编辑</button>
        </view>
        <view class="actions" v-else>
          <button :disabled="busy" @click="closePanel">取消</button>
          <button class="primary" :disabled="busy" :loading="busy" @click="save">保存</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { resourceApi, RESOURCE_TYPES, uploadAcademicFile, previewAcademicFile } from '@/common/api/academic'
import { msgInfo, msgSuccess, confirm } from '@/common/utils/modal'

const { contentPaddingTop } = useStatusBar()
const meta = ref({ fields: [] })
const isStudent = computed(() => meta.value.key === 'student')
const studentClass = ref(''), studentGrade = ref(''), studentStatus = ref('')
const studentStatusOptions = computed(() => ['全部学籍状态', ...(meta.value.fields.find(field => field.key === 'status')?.options || [])])
const ready = ref(false), records = ref([]), total = ref(0), keyword = ref('')
const loading = ref(false), busy = ref(false), error = ref(''), page = ref(1), hasMore = ref(false)
const mode = ref(''), current = ref(null), editingId = ref(null), form = ref({})
const now = new Date()
const today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
let api, resourceType
let lastAppend = false
let appliedQuery = {}
const summaryFields = computed(() => isStudent.value
  ? ['studentNo', 'className', 'major', 'grade'].map(key => meta.value.fields.find(field => field.key === key)).filter(Boolean)
  : meta.value.fields.filter(f => f.key !== meta.value.titleKey && ['text', 'date', 'decimal', 'number'].includes(f.type)).slice(0, 3))
function display(field, value) {
  if (value === null || value === undefined || value === '') return '未填写'
  if (field.type === 'date') return String(value).slice(0, 10)
  if (field.key === 'status' && ['course', 'schedule'].includes(resourceType)) return String(value) === '0' ? '正常' : '停用'
  if (['isCurrent', 'isRepresentative'].includes(field.key)) return String(value) === '1' ? '是' : '否'
  return String(value)
}
function badge(item) {
  const field = meta.value.fields.find(f => ['paperModel', 'status'].includes(f.key))
  return field ? display(field, item[field.key]) : ''
}
function optionLabels(field) { return field.options.map(value => display(field, value)) }
function optionIndex(field) { return Math.max(0, field.options.indexOf(String(form.value[field.key]))) }

async function initialize() {
  error.value = ''
  try { meta.value = await api.metadata(); ready.value = true; await loadList() }
  catch (e) { error.value = e.message || '页面加载失败' }
}
onLoad(options => {
  resourceType = options.type
  if (!RESOURCE_TYPES.includes(resourceType)) { error.value = '不支持的功能'; return }
  api = resourceApi(resourceType)
  initialize()
})
async function loadList(append = false) {
  if (loading.value || !ready.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''
  lastAppend = append
  const nextPage = append ? page.value + 1 : 1
  const query = append ? appliedQuery : { keyword: keyword.value.trim(),
    ...(isStudent.value ? { className: studentClass.value.trim(), grade: studentGrade.value.trim(), status: studentStatus.value } : {}) }
  try {
    const result = await api.list({ ...query, pageNum: nextPage, pageSize: 10 })
    records.value = append ? records.value.concat(result.data) : result.data
    appliedQuery = query
    total.value = result.total; page.value = nextPage
    hasMore.value = records.value.length < result.total && result.data.length > 0
  } catch (e) { error.value = e.message || '数据加载失败' }
  finally { loading.value = false }
}
function retry() { if (!api) return; ready.value ? loadList(lastAppend) : initialize() }
function clearSearch() { keyword.value = ''; studentClass.value = ''; studentGrade.value = ''; studentStatus.value = ''; loadList() }
function changeStudentStatus(event) { studentStatus.value = Number(event.detail.value) === 0 ? '' : studentStatusOptions.value[Number(event.detail.value)]; loadList() }
onPullDownRefresh(async () => { try { if (api) await (ready.value ? loadList() : initialize()) } finally { uni.stopPullDownRefresh() } })
onReachBottom(() => loadList(true))
function closePanel() { if (!busy.value) mode.value = '' }
function openCreate() {
  editingId.value = null
  form.value = Object.fromEntries(meta.value.fields.map(field => [field.key, field.type === 'select' ? field.options[0] : '']))
  mode.value = 'edit'
}
async function openDetail(id) {
  if (busy.value) return
  busy.value = true
  try { current.value = await api.detail(id); mode.value = 'detail' }
  catch { /* request 已提示 */ }
  finally { busy.value = false }
}
function editCurrent() {
  editingId.value = current.value.id
  form.value = Object.fromEntries(meta.value.fields.map(field => [field.key,
    current.value[field.key] == null ? '' : field.type === 'date' ? String(current.value[field.key]).slice(0, 10) : String(current.value[field.key])]))
  mode.value = 'edit'
}
async function save() {
  if (busy.value) return
  for (const field of meta.value.fields) {
    const value = String(form.value[field.key] ?? '').trim()
    if (field.required && !value) { msgInfo('请填写' + field.label); return }
    if (field.maxLength && value.length > field.maxLength) { msgInfo(field.label + '内容过长'); return }
  }
  busy.value = true
  try {
    const data = Object.fromEntries(Object.entries(form.value).map(([key, value]) => [key, typeof value === 'string' ? value.trim() : value]))
    if (editingId.value) await api.update(editingId.value, data)
    else await api.add(data)
    mode.value = ''; msgSuccess('保存成功'); await loadList()
  } catch { /* 表单保留，允许修正后重试 */ }
  finally { busy.value = false }
}
async function removeCurrent() {
  if (busy.value) return
  const id = current.value.id
  busy.value = true
  try {
    if (!await confirm('确定删除“' + current.value[meta.value.titleKey] + '”吗？', '删除确认')) return
    await api.remove(id); mode.value = ''; msgSuccess('已删除'); await loadList()
  } catch { /* request 已提示 */ }
  finally { busy.value = false }
}
async function chooseFile() {
  if (busy.value) return
  try {
    const file = await new Promise((resolve, reject) => {
      const options = { count: 1, type: 'file', extension: ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'png', 'jpg', 'jpeg'],
        success: result => resolve(result.tempFiles[0]), fail: reject }
      // #ifdef MP-WEIXIN
      uni.chooseMessageFile(options)
      // #endif
      // #ifdef H5
      options.type = 'all'
      uni.chooseFile(options)
      // #endif
    })
    if (file.size > 10 * 1024 * 1024) { msgInfo('文件不能超过 10MB'); return }
    busy.value = true
    const uploaded = await uploadAcademicFile(file.path || file.tempFilePath)
    Object.assign(form.value, uploaded)
    msgSuccess('上传成功，保存后生效')
  } catch (e) { if (!String(e.errMsg || '').includes('cancel')) msgInfo(e.message || '文件上传失败') }
  finally { busy.value = false }
}
async function previewFile(url) { try { await previewAcademicFile(url) } catch (e) { msgInfo(e.message || '文件预览失败') } }
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 40rpx; }
.toolbar { padding: 24rpx; }
.search-row, .heading, .card-heading, .panel-heading, .actions, .date-row { display: flex; align-items: center; gap: 16rpx; }
.heading { justify-content: space-between; margin-top: 24rpx; font-size: 26rpx; color: #666; }
button { margin: 0; font-size: 26rpx; flex-shrink: 0; }
.primary { background: #ef9736; color: white; }
.danger { color: #d4380d; background: #fff2e8; }
.search { flex: 1; min-width: 0; background: white; padding: 16rpx; border-radius: 14rpx; font-size: 26rpx; }
.student-filters { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 16rpx; }
.student-filters .search { flex: 1; min-width: 180rpx; }
.filter-select { padding: 16rpx; background: white; border-radius: 14rpx; font-size: 25rpx; }
.card { margin: 0 24rpx 20rpx; padding: 28rpx; border-radius: 20rpx; background: white; }
.card-heading { align-items: flex-start; justify-content: space-between; margin-bottom: 18rpx; }
.title { flex: 1; font-size: 30rpx; font-weight: 600; line-height: 1.5; }
.tag { color: #d47c18; background: #fff5e9; font-size: 22rpx; padding: 6rpx 12rpx; border-radius: 8rpx; }
.summary { color: #777; font-size: 25rpx; line-height: 1.8; word-break: break-all; }
.card-footer { color: #999; font-size: 24rpx; text-align: right; margin-top: 20rpx; }
.empty { padding: 40rpx 24rpx; color: #888; font-size: 26rpx; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 20rpx; }
.more { margin: 20rpx auto; }
.mask { position: fixed; top: 0; right: 0; bottom: 0; left: 0; background: rgba(0,0,0,.4); z-index: 1100; display: flex; align-items: flex-end; }
.panel { width: 100%; max-height: 88vh; background: white; border-radius: 28rpx 28rpx 0 0; padding-bottom: env(safe-area-inset-bottom); }
.panel-heading { justify-content: space-between; padding: 24rpx 28rpx; border-bottom: 1rpx solid #eee; font-size: 32rpx; font-weight: 600; }
.panel-body { height: 60vh; }
.field { margin: 24rpx 28rpx; }
.label { display: block; font-size: 26rpx; color: #666; margin-bottom: 14rpx; }
.required { color: #d4380d; }
.value { display: block; font-size: 28rpx; line-height: 1.6; white-space: pre-wrap; word-break: break-all; }
.input { display: block; box-sizing: border-box; background: #f6f6f6; padding: 18rpx; border-radius: 12rpx; font-size: 28rpx; height: 80rpx; }
.textarea { width: 100%; height: 180rpx; }
.arrow { float: right; color: #999; }
.date-row picker { flex: 1; }
.actions { padding: 20rpx 28rpx; border-top: 1rpx solid #eee; }
.actions button { flex: 1; }
.audit, .hint { display: block; font-size: 23rpx; color: #999; line-height: 1.7; margin-top: 12rpx; }
.audit { margin: 28rpx; }
.audit text { display: block; }
.file-name { display: block; margin-bottom: 16rpx; font-size: 26rpx; word-break: break-all; }
.panel-spacer { height: 30rpx; }
</style>
