<template>
  <view class="page"><nav-bar title="科研统计" :show-back="true" /><view :style="{paddingTop:contentPaddingTop}"></view>
    <view v-if="error" class="card" @click="load">{{error}}，点击重试</view><view v-if="loading" class="hint">正在加载…</view>
    <template v-if="data">
      <view class="overview"><view v-for="item in cards" :key="item.key" class="card"><text class="number">{{data[item.key]===null?'无权限':data[item.key]}}</text><text>{{item.label}}</text></view></view>
      <view class="card"><text class="title">近 5 年论文发表趋势</text><view v-for="item in data.paperTrend" :key="item.year" class="row"><text>{{item.year}}</text><view class="track"><view class="fill" :style="{width:width(item.total,trendMax)}"></view></view><text>{{item.total}}</text></view><text v-if="!data.paperTrend.length">暂无可展示数据</text></view>
      <view class="card"><text class="title">项目类别分布</text><view v-for="item in data.categories" :key="item.name" class="row"><text>{{item.name}}</text><view class="track"><view class="fill" :style="{width:width(item.value,data.projectTotal)}"></view></view><text>{{item.value}}</text></view><text v-if="!data.categories.length">暂无可展示数据</text></view>
      <view class="card"><text class="title">负责人项目数量排名</text><view v-for="item in data.leaders" :key="item.name" class="row"><text>{{item.name}}</text><text>{{item.value}} 项</text></view><text v-if="!data.leaders.length">暂无可展示数据</text></view>
      <view class="card"><text class="title">最近 10 条动态</text><view v-for="item in data.activities" :key="item.id" class="activity"><text>{{item.actor}} · {{item.title}}</text><text>{{item.time}}</text></view><text v-if="!data.activities.length">暂无操作记录</text></view>
    </template>
  </view>
</template>
<script setup>
import { ref, computed } from 'vue'
import { onShow,onPullDownRefresh } from '@dcloudio/uni-app'
import NavBar from '@/components/nav-bar/nav-bar.vue'
import { useStatusBar } from '@/composables/useStatusBar'
import { get } from '@/common/utils/request'
const { contentPaddingTop }=useStatusBar()
const data=ref(null),loading=ref(false),error=ref('')
const cards=[{label:'项目总数',key:'projectTotal'},{label:'论文总数',key:'paperTotal'},{label:'进行中项目',key:'runningProjects'},{label:'今年论文数',key:'papersThisYear'}]
const trendMax=computed(()=>Math.max(1,...(data.value?.paperTrend||[]).map(x=>x.total)))
const width=(value,max)=>`${Math.max(0,Number(value)||0)/Math.max(1,Number(max)||0)*100}%`
async function load(){if(loading.value)return;loading.value=true;error.value='';try{data.value=await get('/research/dashboard')}catch(e){error.value=e.message||'统计加载失败'}finally{loading.value=false}}
onShow(load)
onPullDownRefresh(async()=>{try{await load()}finally{uni.stopPullDownRefresh()}})
</script>
<style scoped>
.page{padding:24rpx;background:#f5f7fa;min-height:100vh}.card{background:white;border-radius:18rpx;padding:28rpx;margin-bottom:24rpx}.overview{display:grid;grid-template-columns:1fr 1fr;gap:20rpx}.overview .card{display:flex;flex-direction:column;margin-bottom:0;gap:14rpx}.overview{margin-bottom:24rpx}.number{font-size:48rpx;color:#4d8ef9;font-weight:600}.title{font-weight:600;display:block;margin-bottom:24rpx}.row{display:flex;align-items:center;justify-content:space-between;gap:16rpx;margin:24rpx 0;font-size:26rpx}.track{height:16rpx;background:#eef3fb;flex:1;border-radius:8rpx}.fill{height:100%;background:#4d8ef9;border-radius:8rpx}.activity{display:flex;flex-direction:column;font-size:25rpx;gap:8rpx;margin:20rpx 0}.activity text:last-child,.hint{color:#909399}.hint{padding:20rpx}
</style>
