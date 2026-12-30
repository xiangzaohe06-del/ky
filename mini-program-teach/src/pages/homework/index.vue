<template>
  <view class="hw-page">
    <NavBar title="作业管理" :show-back="true" /><view :style="{ height: contentPaddingTop }"></view>
    <view class="hw-toolbar">
      <view class="hw-row"><input v-model="keyword" class="hw-input hw-grow" placeholder="标题、课程或班级" :disabled="loading" confirm-type="search" @confirm="loadList()" /><button size="mini" :disabled="loading" @click="loadList()">搜索</button><button size="mini" :disabled="loading" @click="reset">重置</button></view>
      <view class="hw-row hw-spread hw-gap"><picker :range="stateLabels" :value="stateIndex" :disabled="loading" @change="changeFilter"><view class="hw-select">{{ stateLabels[stateIndex] }} ▾</view></picker><button class="hw-primary" size="mini" @click="editing = true">＋ 发布作业</button></view>
      <text class="hw-hint">共 {{ total }} 次作业，可查看未交、待批改、已批改及退回修改情况。</text>
    </view>
    <view v-for="task in tasks" :key="task.id" class="hw-card" @click="openTask(task.id)">
      <view class="hw-row hw-spread"><text class="hw-title hw-grow">{{ task.title }}</text><text class="hw-badge">{{ homeworkStates[task.state] }}</text></view>
      <text class="hw-muted">{{ task.courseName }} · {{ task.className }}</text><text class="hw-muted">截止：{{ homeworkTime(task.dueAt) }}</text>
      <view class="hw-row hw-spread hw-gap"><text>已交 {{ task.submitted }}/{{ task.expected }} · 已批 {{ task.reviewed }}</text><text class="hw-link">查看 ›</text></view>
    </view>
    <view v-if="error && !loading" class="hw-empty"><text>{{ error }}</text><button size="mini" @click="loadList(lastAppend)">重试</button></view>
    <view v-else-if="loading" class="hw-empty">加载中…</view><view v-else-if="!tasks.length" class="hw-empty">暂无作业，点击“发布作业”开始</view><button v-else-if="hasMore" class="hw-more" size="mini" @click="loadList(true)">加载更多</button>
    <view class="hw-empty"><text class="hw-link" @click="openStudent">打开学生作业入口</text></view>
    <HomeworkEditor :visible="editing" @close="editing = false" @saved="published" />
  </view>
</template>
<script setup>
import { ref } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import HomeworkEditor from '@/components/homework-editor/homework-editor.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { listHomework, homeworkStates, homeworkTime } from '@/common/api/homework'
const { contentPaddingTop } = useStatusBar()
const keyword = ref(''), stateIndex = ref(0), tasks = ref([]), total = ref(0), page = ref(1), hasMore = ref(false), loading = ref(false), error = ref(''), editing = ref(false), lastAppend = ref(false)
const stateLabels = ['全部作业', '收交中', '接收补交', '已关闭', '已取消'], states = ['', 'open', 'late', 'closed', 'cancelled']
let appliedQuery = {}
async function loadList(append = false) {
  if (loading.value || (append && !hasMore.value)) return
  loading.value = true; error.value = ''; lastAppend.value = append
  const next = append ? page.value + 1 : 1, query = append ? appliedQuery : { keyword: keyword.value.trim(), state: states[stateIndex.value] }
  try { const result = await listHomework({ ...query, pageNum: next, pageSize: 10 }); tasks.value = append ? tasks.value.concat(result.data) : result.data; total.value = result.total; page.value = next; appliedQuery = query; hasMore.value = tasks.value.length < result.total && result.data.length > 0 }
  catch (e) { error.value = e.message || '作业加载失败' } finally { loading.value = false }
}
onShow(() => loadList()); onReachBottom(() => loadList(true))
onPullDownRefresh(async () => { try { await loadList() } finally { uni.stopPullDownRefresh() } })
function reset() { keyword.value = ''; stateIndex.value = 0; loadList() }
function changeFilter(event) { stateIndex.value = Number(event.detail.value); loadList() }
function openTask(id) { uni.navigateTo({ url: '/pages/homework/detail?id=' + id }) }
function published(id) { editing.value = false; openTask(id) }
function openStudent() { uni.navigateTo({ url: '/pages/homework-submit/index' }) }
</script>
<style>page { padding-top: 0; }</style>
<style lang="scss" scoped>@import './homework.scss';</style>
