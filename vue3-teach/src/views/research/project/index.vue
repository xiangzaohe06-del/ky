<template>
  <div class="app-container">
    <el-card>
      <el-form :inline="true" @submit.prevent="search">
        <el-form-item label="项目编号"><el-input v-model="query.prjCode" clearable maxlength="100" @keyup.enter="search" /></el-form-item>
        <el-form-item label="项目名称"><el-input v-model="query.prjName" clearable maxlength="100" @keyup.enter="search" /></el-form-item>
        <el-form-item label="类别"><el-select v-model="query.prjType" clearable><el-option v-for="(c,i) in categories" :key="i" :value="i+1" :label="c" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.prjStatus" clearable><el-option v-for="s in statuses" :key="s" :value="s" :label="s" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="search">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
      </el-form>
      <div class="toolbar"><el-button v-if="can('research:project:add')" type="primary" @click="editor.openDialog()">新增项目</el-button><el-button v-if="can('research:project:delete')" type="danger" :disabled="!selected.length || deleting" @click="remove(selected)">批量删除</el-button><el-button v-if="can('research:project:export')" :loading="exporting" @click="exportRows">导出</el-button></div>
      <el-alert v-if="error" title="项目加载失败，请重试" type="error" :closable="false" />
      <el-table v-loading="loading" :data="rows" @selection-change="selected=$event.map(x=>x.Id)" @sort-change="sort">
        <el-table-column type="selection" width="45" />
        <el-table-column prop="PrjCode" label="项目编号" min-width="120" />
        <el-table-column prop="PrjName" label="项目名称" min-width="160"><template #default="scope"><el-button type="text" @click="detail(scope.row.Id)">{{scope.row.PrjName}}</el-button></template></el-table-column>
        <el-table-column label="类别"><template #default="scope">{{categoryName(scope.row.PrjType)}}</template></el-table-column>
        <el-table-column prop="Manager" label="负责人" />
        <el-table-column prop="PrjStatus" label="状态" />
        <el-table-column prop="Money" label="预算（元）" min-width="120" />
        <el-table-column prop="StartDate" label="开始日期" sortable="custom" min-width="130"><template #default="scope">{{date(scope.row.StartDate)}}</template></el-table-column>
        <el-table-column prop="EndDate" label="结束日期" sortable="custom" min-width="130"><template #default="scope">{{date(scope.row.EndDate)}}</template></el-table-column>
        <el-table-column prop="CreateTime" label="创建时间" sortable="custom" min-width="150"><template #default="scope">{{scope.row.CreateTime?.replace('T',' ')}}</template></el-table-column>
        <el-table-column label="操作" width="160"><template #default="scope"><el-button v-if="can('research:project:edit')" type="text" @click="editor.openDialog(scope.row)">编辑</el-button><el-button v-if="can('research:project:delete')" type="text" :disabled="deleting" @click="remove([scope.row.Id])">删除</el-button></template></el-table-column>
      </el-table>
      <el-pagination :total="total" :current-page="query.pageNum" :page-size="query.pageSize" layout="total, sizes, prev, pager, next" @current-change="page" @size-change="size" />
    </el-card>
    <EditModule ref="editor" @saved="load" />
    <el-dialog v-model="detailVisible" title="项目详情" width="900px">
      <el-descriptions v-if="current" :column="2" border>
        <el-descriptions-item label="编号">{{current.PrjCode}}</el-descriptions-item><el-descriptions-item label="名称">{{current.PrjName}}</el-descriptions-item>
        <el-descriptions-item label="类别">{{categoryName(current.PrjType)}}</el-descriptions-item><el-descriptions-item label="状态">{{current.PrjStatus}}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{current.Manager || '未填写'}}</el-descriptions-item><el-descriptions-item label="预算（元）">{{current.Money}}</el-descriptions-item>
        <el-descriptions-item label="开始日期">{{date(current.StartDate)}}</el-descriptions-item><el-descriptions-item label="结束日期">{{date(current.EndDate)}}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="2">{{current.PrjDesc || '无'}}</el-descriptions-item>
        <el-descriptions-item label="附件" :span="2"><a v-if="current.Attachment" :href="fileUrl(current.Attachment)" target="_blank" rel="noopener">查看项目附件</a><span v-else>无</span></el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{current.Remark || '无'}}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{current.CreateBy || '未记录'}}</el-descriptions-item><el-descriptions-item label="创建时间">{{current.CreateTime}}</el-descriptions-item>
        <el-descriptions-item label="更新人">{{current.UpdateBy || '未记录'}}</el-descriptions-item><el-descriptions-item label="更新时间">{{current.UpdateTime}}</el-descriptions-item>
      </el-descriptions>
      <h3>关联论文</h3>
      <p v-if="!can('research:paper:list')">当前角色没有论文查看权限</p>
      <template v-else><el-alert v-if="paperError" title="关联论文加载失败，可重新打开详情重试" type="error" :closable="false" /><el-table v-loading="paperLoading" :data="papers"><el-table-column prop="paperTitle" label="标题" /><el-table-column prop="paperAuthor" label="作者" /><el-table-column prop="journal" label="期刊 / 会议" /><el-table-column prop="publishDate" label="发表日期" /><el-table-column label="全文"><template #default="scope"><a v-if="scope.row.fileUrl" :href="fileUrl(scope.row.fileUrl)" target="_blank" rel="noopener">PDF</a></template></el-table-column></el-table><el-pagination :total="paperTotal" :current-page="paperPage" :page-size="10" layout="total, prev, pager, next" @current-change="loadPapers" /></template>
    </el-dialog>
  </div>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessageBox, ElMessage } from 'element-plus';
import EditModule from './component/editModule.vue';
import { listProject, getProject, projectPapers, delProject, exportProject } from '/@/api/research/project';
import { can, categories, statuses, categoryName, fileUrl, downloadExport } from '/@/api/research/shared';
const defaults = () => ({ pageNum: 1, pageSize: 10, prjCode: '', prjName: '', prjType: '', prjStatus: '', sortBy: 'createTime', sortOrder: 'desc' });
const query = reactive<any>(defaults()), rows=ref<any[]>([]), total=ref(0), loading=ref(false), error=ref(false), selected=ref<number[]>([]), editor=ref<any>(), deleting=ref(false), exporting=ref(false);
const detailVisible=ref(false), current=ref<any>(), papers=ref<any[]>([]), paperTotal=ref(0), paperPage=ref(1), paperLoading=ref(false), paperError=ref(false);
const date=(value: string) => value?.slice(0,10) || '未填写';
let requestId=0;
async function load() {
  const id=++requestId; loading.value=true; error.value=false;
  try { const res:any=await listProject({...query}); if(id!==requestId)return; rows.value=res.data.data; total.value=res.data.total; selected.value=[]; if(!rows.value.length && total.value>0 && query.pageNum>1){query.pageNum=1; await load();} }
  catch(_){if(id===requestId)error.value=true;} finally {if(id===requestId)loading.value=false;}
}
function search(){query.pageNum=1;load();} function reset(){Object.assign(query,defaults());load();} function page(n:number){query.pageNum=n;load();} function size(n:number){query.pageSize=n;search();}
function sort({prop,order}:any){query.sortBy=({StartDate:'startDate',EndDate:'endDate',CreateTime:'createTime'} as any)[prop]||'createTime';query.sortOrder=order==='ascending'?'asc':'desc';search();}
async function remove(ids:number[]){try{await ElMessageBox.confirm('确认删除所选项目？有关联论文的项目需先调整论文归属。','删除项目',{type:'warning'});}catch(_){return;}deleting.value=true;try{await delProject(ids);ElMessage.success('删除成功');await load();}catch(_){}finally{deleting.value=false;}}
async function exportRows(){exporting.value=true;try{const res:any=await exportProject({...query});downloadExport(res.data);}catch(_){}finally{exporting.value=false;}}
async function detail(id:number){try{const res:any=await getProject(id);current.value=res.data;papers.value=[];paperTotal.value=0;paperPage.value=1;detailVisible.value=true;if(can('research:paper:list'))await loadPapers(1);}catch(_){}}
async function loadPapers(n:number){paperLoading.value=true;paperError.value=false;try{const res:any=await projectPapers(current.value.Id,n);papers.value=res.data.data;paperTotal.value=res.data.total;paperPage.value=n;}catch(_){paperError.value=true;}finally{paperLoading.value=false;}}
onMounted(load);
</script>
<style scoped>.toolbar{display:flex;gap:10px;margin-bottom:18px}.el-pagination{margin-top:18px}h3{margin:24px 0 12px}a{color:#409eff}</style>
