<template>
  <div class="research-home" v-loading="loading">
    <div class="heading"><div><h2>科研工作台</h2><p>项目进展与科研成果</p></div><el-button :loading="loading" @click="load">刷新统计</el-button></div>
    <el-alert v-if="error" title="统计加载失败，请点击刷新重试" type="error" :closable="false" />
    <el-alert v-if="!allowed" title="当前角色没有科研查看权限，请联系管理员配置" type="info" :closable="false" />
    <template v-if="data">
      <div class="cards"><el-card v-for="card in cards" :key="card.label"><span>{{card.label}}</span><strong>{{data[card.key]===null?'无权限':data[card.key]}}</strong></el-card></div>
      <div class="charts"><el-card><template #header>近 5 年论文发表趋势</template><div ref="trendRef" class="chart"></div></el-card><el-card><template #header>项目类别分布</template><div ref="categoryRef" class="chart"></div></el-card></div>
      <el-card><template #header>负责人项目数量排名（前 10 位）</template><div ref="leaderRef" class="chart"></div></el-card>
      <el-card class="activity"><template #header>近期动态 · 最近 10 条</template><el-table :data="data.activities" empty-text="暂无操作记录"><el-table-column prop="time" label="时间" width="190" /><el-table-column prop="actor" label="操作人" /><el-table-column prop="title" label="模块" /><el-table-column label="操作"><template #default="scope">{{actionName(scope.row)}}</template></el-table-column><el-table-column label="结果"><template #default="scope">{{scope.row.status==='0'?'成功':'失败'}}</template></el-table-column></el-table></el-card>
    </template>
  </div>
</template>
<script setup lang="ts">
import { ref, nextTick, onMounted, onActivated, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts/core';
import { LineChart, PieChart, BarChart } from 'echarts/charts';
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import { getDashboard, can } from '/@/api/research/shared';
echarts.use([LineChart,PieChart,BarChart,GridComponent,TooltipComponent,LegendComponent,TitleComponent,CanvasRenderer]);
const loading=ref(false),error=ref(false),data=ref<any>(),trendRef=ref<HTMLElement>(),categoryRef=ref<HTMLElement>(),leaderRef=ref<HTMLElement>();
const allowed=can('research:project:list')||can('research:paper:list');
const cards=[{label:'项目总数',key:'projectTotal'},{label:'论文总数',key:'paperTotal'},{label:'进行中项目',key:'runningProjects'},{label:'今年论文数',key:'papersThisYear'}];
let charts:any[]=[];
function actionName(row:any){return row.title==='登录'?'登录':({1:'新增',2:'编辑',3:'删除',5:'导出'} as any)[row.action]||'其他操作';}
function draw(){
  charts.forEach(chart=>chart.dispose());charts=[];
  const d=data.value;
  function chart(el:any,option:any,empty:boolean){if(!el)return;const instance=echarts.init(el);instance.setOption(empty?{title:{text:'暂无可展示数据',left:'center',top:'center',textStyle:{fontSize:14,color:'#909399'}}}:option);charts.push(instance);}
  chart(trendRef.value,{tooltip:{trigger:'axis'},grid:{left:50,right:25,bottom:35},xAxis:{type:'category',data:d.paperTrend.map((x:any)=>String(x.year))},yAxis:{type:'value',minInterval:1},series:[{type:'line',data:d.paperTrend.map((x:any)=>x.total),smooth:false,areaStyle:{opacity:0.1}}]},!d.paperTrend.length);
  chart(categoryRef.value,{tooltip:{trigger:'item'},legend:{bottom:0},series:[{type:'pie',radius:['40%','65%'],data:d.categories}]},!d.categories.length);
  chart(leaderRef.value,{tooltip:{trigger:'axis'},grid:{left:50,right:25,bottom:65},xAxis:{type:'category',data:d.leaders.map((x:any)=>x.name),axisLabel:{interval:0,rotate:20}},yAxis:{type:'value',minInterval:1},series:[{type:'bar',barMaxWidth:50,data:d.leaders.map((x:any)=>x.value)}]},!d.leaders.length);
}
async function load(){if(!allowed||loading.value)return;loading.value=true;error.value=false;try{const res:any=await getDashboard();data.value=res.data;await nextTick();draw();}catch(_){error.value=true;}finally{loading.value=false;}}
function resize(){charts.forEach(chart=>chart.resize());}
onMounted(()=>{load();window.addEventListener('resize',resize);});
onActivated(()=>{if(data.value)load();resize();});
onBeforeUnmount(()=>{window.removeEventListener('resize',resize);charts.forEach(chart=>chart.dispose());});
</script>
<style scoped lang="scss">
.research-home{padding:20px}.heading{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px}.heading h2{margin-bottom:8px}.heading p{color:#909399}.cards{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin:20px 0}.cards span{color:#606266}.cards strong{display:block;font-size:32px;margin-top:18px;color:#303133}.charts{display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:16px}.chart{height:300px;width:100%}.activity{margin-top:16px}@media(max-width:900px){.cards{grid-template-columns:repeat(2,1fr)}.charts{grid-template-columns:1fr}}
</style>
