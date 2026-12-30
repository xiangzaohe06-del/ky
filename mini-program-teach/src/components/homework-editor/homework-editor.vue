<template>
  <view v-if="visible" class="mask" @click="cancel"><view class="panel" @click.stop>
    <view class="row spread header"><text>{{ task ? '编辑作业' : '发布作业' }}</text><button size="mini" :disabled="busy" @click="cancel">取消</button></view>
    <scroll-view scroll-y class="body">
      <view v-if="error" class="field hint">{{ error }}<button size="mini" :disabled="busy" @click="loadReferences">重试</button></view>
      <view class="field"><text class="label">* 课程</text><text v-if="task">{{ task.courseName }} · {{ task.semester }}</text><picker v-else :range="courses" range-key="courseName" :value="courseIndex" :disabled="busy" @change="courseIndex = Number($event.detail.value)"><view class="input">{{ courses[courseIndex]?.courseName || '请先在课程管理中新增课程' }} ▾</view></picker></view>
      <view class="field"><text class="label">* 班级</text><text v-if="task">{{ task.className }}（发布后名单固定）</text><picker v-else :range="classLabels" :value="classIndex" :disabled="busy" @change="classIndex = Number($event.detail.value)"><view class="input">{{ classLabels[classIndex] || '请先录入该班在读学生' }} ▾</view></picker></view>
      <view class="field"><text class="label">* 作业标题</text><input v-model="form.title" class="input" maxlength="150" :disabled="busy" /></view>
      <view class="field"><text class="label">* 作业要求</text><textarea v-model="form.description" class="input textarea" maxlength="10000" :disabled="busy" placeholder="说明作业内容、提交格式和评分要求" /></view>
      <view class="field"><text class="label">* 截止时间</text><view class="row"><picker mode="date" :value="form.date" :disabled="busy" @change="form.date = $event.detail.value"><view class="input">{{ form.date }}</view></picker><picker mode="time" :value="form.time" :disabled="busy" @change="form.time = $event.detail.value"><view class="input">{{ form.time }}</view></picker></view></view>
      <view class="field row spread"><text>截止后允许补交</text><switch :checked="form.allowLate" :disabled="busy" color="#ef9736" @change="form.allowLate = $event.detail.value" /></view>
      <view class="field"><text class="label">* 作业满分（1～100，发布后固定）</text><input v-model="form.maxScore" class="input" type="digit" maxlength="6" :disabled="busy || !!task" /></view>
      <view class="field"><text class="label">作业附件（最多5个，每个10MB）</text><view v-for="file in form.attachments" :key="file.id" class="file row spread"><text class="grow">{{ file.name }}</text><button size="mini" :disabled="busy" @click="removeFile(file)">移除</button></view><button size="mini" :disabled="busy || form.attachments.length >= 5" @click="addFile">上传附件</button><text class="hint">支持PDF、Office、文本、图片和ZIP。</text></view>
    </scroll-view>
    <view class="footer"><button class="primary" :disabled="busy" :loading="busy" @click="save">{{ task ? '保存修改' : '立即发布' }}</button></view>
  </view></view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { resourceApi } from '@/common/api/academic'
import { attendanceClasses } from '@/common/api/attendance'
import { publishHomework, editHomework, chooseHomeworkFile, uploadHomeworkFile, deleteHomeworkFile, stagedFile } from '@/common/api/homework'
import { msgInfo, msgSuccess } from '@/common/utils/modal'
const props = defineProps({ visible: Boolean, task: { type: Object, default: null } })
const emit = defineEmits(['close', 'saved'])
const busy = ref(false), error = ref(''), courses = ref([]), classes = ref([]), courseIndex = ref(0), classIndex = ref(0), form = ref({ attachments: [] })
const classLabels = computed(() => classes.value.map(item => item.className + '（' + item.students + '人）'))
function localDate(date) { return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}` }
watch(() => props.visible, visible => {
  if (!visible) return
  const due = props.task ? String(props.task.dueAt).replace('T', ' ') : localDate(new Date(Date.now() + 7 * 86400000)) + ' 23:59'
  form.value = { title: props.task?.title || '', description: props.task?.description || '', date: due.slice(0, 10), time: due.slice(11, 16),
    allowLate: props.task ? Number(props.task.allowLate) === 1 || props.task.allowLate === true : false, maxScore: String(props.task?.maxScore || 100), attachments: (props.task?.attachments || []).map(file => ({ ...file })) }
  error.value = ''; if (!props.task) loadReferences()
})
async function loadReferences() {
  if (busy.value) return
  busy.value = true; error.value = ''
  try {
    const all = []; let page = 1
    while (true) { const result = await resourceApi('course').list({ pageNum: page++, pageSize: 100 }); all.push(...result.data); if (all.length >= result.total || !result.data.length) break }
    courses.value = all; classes.value = await attendanceClasses(); courseIndex.value = 0; classIndex.value = 0
  } catch (e) { error.value = e.message || '课程班级加载失败' } finally { busy.value = false }
}
async function cancel() {
  if (busy.value) return
  busy.value = true
  await Promise.allSettled(form.value.attachments.filter(stagedFile).map(file => deleteHomeworkFile(file.id)))
  busy.value = false; emit('close')
}
async function addFile() {
  if (busy.value) return
  try {
    const file = await chooseHomeworkFile()
    if (file.size > 10 * 1024 * 1024) { msgInfo('附件不能超过10MB'); return }
    busy.value = true; form.value.attachments.push(await uploadHomeworkFile(file.path || file.tempFilePath))
  } catch (e) { if (!String(e.errMsg || '').includes('cancel')) msgInfo(e.message || '附件上传失败') } finally { busy.value = false }
}
async function removeFile(file) {
  if (busy.value) return
  busy.value = true
  try { if (stagedFile(file)) await deleteHomeworkFile(file.id); form.value.attachments = form.value.attachments.filter(item => item.id !== file.id) }
  catch { /* 请求已提示 */ } finally { busy.value = false }
}
async function save() {
  if (busy.value) return
  if (!form.value.title.trim() || !form.value.description.trim()) { msgInfo('请填写作业标题和要求'); return }
  if (!/^\d{1,3}(\.\d{1,2})?$/.test(form.value.maxScore) || Number(form.value.maxScore) < 1 || Number(form.value.maxScore) > 100) { msgInfo('满分须为1～100，最多两位小数'); return }
  if (!props.task && (!courses.value[courseIndex.value] || !classes.value[classIndex.value])) { msgInfo('请选择课程和班级'); return }
  const body = { courseId: props.task?.courseId || courses.value[courseIndex.value].id, className: props.task?.className || classes.value[classIndex.value].className,
    title: form.value.title.trim(), description: form.value.description.trim(), dueAt: form.value.date + ' ' + form.value.time + ':00', allowLate: form.value.allowLate,
    maxScore: Number(form.value.maxScore), attachments: form.value.attachments.map(file => file.id) }
  busy.value = true
  try { const task = props.task ? (await editHomework(props.task.id, body), props.task) : await publishHomework(body); msgSuccess('保存成功'); emit('saved', task.id) }
  catch { /* 保留输入 */ } finally { busy.value = false }
}
</script>
<style lang="scss" scoped>
.mask { position: fixed; inset: 0; top: 0; right: 0; bottom: 0; left: 0; z-index: 1100; background: rgba(0,0,0,.4); display: flex; align-items: flex-end; }.panel { width: 100%; background: white; border-radius: 24rpx 24rpx 0 0; padding-bottom: env(safe-area-inset-bottom); }.row { display: flex; align-items: center; gap: 14rpx; }.spread { justify-content: space-between; }.grow { flex: 1; min-width: 0; word-break: break-all; }.header { padding: 24rpx; font-size: 31rpx; font-weight: 600; border-bottom: 1rpx solid #eee; }.body { height: 65vh; }.field { margin: 24rpx; font-size: 27rpx; }.label { display: block; color: #777; margin-bottom: 12rpx; font-size: 26rpx; }.input { box-sizing: border-box; height: 80rpx; padding: 18rpx; background: #f5f5f5; border-radius: 12rpx; font-size: 27rpx; }.textarea { width: 100%; height: 220rpx; }.hint { display: block; color: #999; font-size: 23rpx; line-height: 1.7; margin-top: 12rpx; }.file { padding: 16rpx 0; border-bottom: 1rpx solid #eee; margin-bottom: 16rpx; }.footer { padding: 20rpx 24rpx; border-top: 1rpx solid #eee; }button { margin: 0; font-size: 26rpx; flex-shrink: 0; }.primary { background: #ef9736; color: white; }
</style>
