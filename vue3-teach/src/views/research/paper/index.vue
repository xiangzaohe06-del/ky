<template>
  <div class="app-container"><el-card>
    <el-form :inline="true" @submit.prevent="search">
      <el-form-item label="关键词"><el-input v-model="query.keyword" placeholder="标题、作者、期刊、DOI" clearable maxlength="200" @keyup.enter="search" /></el-form-item>
      <el-form-item label="所属项目"><el-select v-model="query.projectId" clearable filterable><el-option v-for="p in projects" :key="p.id" :label="p.name" :value="p.id" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" @click="search">搜索</el-button><el-button @click="reset">重置</el-button></el-form-item>
    </el-form>
    <el-button v-if="can('research:paper:add')" type="primary" @click="edit()">新增论文</el-button>
    <el-alert v-if="error" title="论文加载失败，请重试" type="error" :closable="false" />
    <el-table v-loading="loading" :data="rows">
      <el-table-column prop="paperTitle" label="标题" min-width="200"><template #default="scope"><el-button type="text" @click="detail(scope.row.id)">{{scope.row.paperTitle}}</el-button></template></el-table-column>
      <el-table-column prop="paperAuthor" label="作者" min-width="130" /><el-table-column prop="journal" label="期刊 / 会议" min-width="140" />
      <el-table-column prop="paperModel" label="类别" /><el-table-column prop="publishDate" label="发表日期" min-width="120" />
      <el-table-column label="所属项目" min-width="150"><template #default="scope">{{projectName(scope.row.projectId)}}</template></el-table-column>
      <el-table-column label="代表作"><template #default="scope">{{Number(scope.row.isRepresentative)?'是':'否'}}</template></el-table-column>
      <el-table-column label="PDF"><template #default="scope"><a v-if="scope.row.fileUrl" :href="fileUrl(scope.row.fileUrl)" target="_blank" rel="noopener">全文</a><span v-else>无</span></template></el-table-column>
      <el-table-column label="操作" width="140"><template #default="scope"><el-button v-if="can('research:paper:edit')" type="text" @click="edit(scope.row.id)">编辑</el-button><el-button v-if="can('research:paper:delete')" type="text" :disabled="deleting" @click="remove(scope.row.id)">删除</el-button></template></el-table-column>
    </el-table>
    <el-pagination :total="total" :page-size="query.pageSize" :current-page="query.pageNum" layout="total, sizes, prev, pager, next" @current-change="page" @size-change="size" />
  </el-card>
  <el-dialog v-model="visible" :title="form.id?'编辑论文':'新增论文'" width="760px" :close-on-click-modal="false" :before-close="beforeClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="115px">
      <el-form-item label="论文标题" prop="paperTitle"><el-input v-model="form.paperTitle" maxlength="200" /></el-form-item>
      <el-form-item label="作者" prop="paperAuthor"><el-input v-model="form.paperAuthor" maxlength="200" placeholder="多位作者使用逗号分隔" /></el-form-item>
      <el-form-item label="论文类别" prop="paperModel"><el-select v-model="form.paperModel"><el-option v-for="c in types" :key="c" :label="c" :value="c" /></el-select></el-form-item>
      <el-form-item label="期刊 / 会议" prop="journal"><el-input v-model="form.journal" maxlength="200" /></el-form-item>
      <el-form-item label="发表日期" prop="publishDate"><el-date-picker v-model="form.publishDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="DOI / 编号"><el-input v-model="form.paperCode" maxlength="100" /></el-form-item>
      <el-form-item label="所属项目"><el-select v-model="form.projectId" clearable filterable placeholder="可不关联项目"><el-option v-for="p in projects" :key="p.id" :label="p.name+'（'+p.code+'）'" :value="p.id" /></el-select></el-form-item>
      <el-form-item label="PDF 全文"><ResearchUpload v-model="form.fileUrl" pdf-only @busy="uploading=$event" /></el-form-item>
      <el-form-item label="代表性成果"><el-switch v-model="form.isRepresentative" active-value="1" inactive-value="0" /></el-form-item>
      <el-form-item label="摘要"><el-input v-model="form.paperAbstract" type="textarea" maxlength="4000" show-word-limit /></el-form-item>
      <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" maxlength="1000" /></el-form-item>
    </el-form>
    <template #footer><el-button :disabled="saving||uploading" @click="visible=false">取消</el-button><el-button type="primary" :loading="saving" :disabled="uploading" @click="save">保存</el-button></template>
  </el-dialog>
  <el-dialog v-model="detailVisible" title="论文详情" width="760px">
    <el-descriptions v-if="current" :column="2" border>
      <el-descriptions-item label="标题" :span="2">{{current.paperTitle}}</el-descriptions-item><el-descriptions-item label="作者" :span="2">{{current.paperAuthor}}</el-descriptions-item>
      <el-descriptions-item label="类别">{{current.paperModel}}</el-descriptions-item><el-descriptions-item label="期刊 / 会议">{{current.journal}}</el-descriptions-item>
      <el-descriptions-item label="发表日期">{{current.publishDate}}</el-descriptions-item><el-descriptions-item label="DOI / 编号">{{current.paperCode || '无'}}</el-descriptions-item>
      <el-descriptions-item label="所属项目">{{projectName(current.projectId)}}</el-descriptions-item><el-descriptions-item label="代表性成果">{{Number(current.isRepresentative)?'是':'否'}}</el-descriptions-item>
      <el-descriptions-item label="PDF 全文" :span="2"><a v-if="current.fileUrl" :href="fileUrl(current.fileUrl)" target="_blank" rel="noopener">查看 PDF</a><span v-else>无</span></el-descriptions-item>
      <el-descriptions-item label="摘要" :span="2">{{current.paperAbstract || '无'}}</el-descriptions-item><el-descriptions-item label="备注" :span="2">{{current.remark || '无'}}</el-descriptions-item>
      <el-descriptions-item label="创建人">{{current.createBy}}</el-descriptions-item><el-descriptions-item label="创建时间">{{current.createTime}}</el-descriptions-item><el-descriptions-item label="更新人">{{current.updateBy}}</el-descriptions-item><el-descriptions-item label="更新时间">{{current.updateTime}}</el-descriptions-item>
    </el-descriptions>
  </el-dialog></div>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import ResearchUpload from '/@/components/researchUpload/index.vue';
import { can, fileUrl, getOptions } from '/@/api/research/shared';
import { listPapers,getPaper,addPaper,updatePaper,deletePaper } from '/@/api/research/paper';
const types=['普通期刊','核心期刊','CSSCI','SCI','EI','会议论文','学位论文','其他'];
const query=reactive<any>({keyword:'',projectId:'',pageNum:1,pageSize:10}),rows=ref<any[]>([]),total=ref(0),projects=ref<any[]>([]),loading=ref(false),error=ref(false),deleting=ref(false);
const defaults=()=>({id:null,paperTitle:'',paperAuthor:'',paperModel:'普通期刊',journal:'',publishDate:'',paperCode:'',projectId:null,fileUrl:'',isRepresentative:'0',paperAbstract:'',remark:''});
const form=ref<any>(defaults()),formRef=ref<any>(),visible=ref(false),saving=ref(false),uploading=ref(false),detailVisible=ref(false),current=ref<any>();
const rules=Object.fromEntries(['paperTitle','paperAuthor','paperModel','journal','publishDate'].map(k=>[k,[{required:true,whitespace:true,message:'此项不能为空',trigger:'change'}]]));
const projectName=(id:any)=>id?(projects.value.find(p=>p.id===Number(id))?.name || `项目 #${id}`):'未关联';
let requestId=0;
async function load(){const id=++requestId;loading.value=true;error.value=false;try{const res:any=await listPapers({...query});if(id!==requestId)return;rows.value=res.data.data;total.value=res.data.total;if(!rows.value.length&&total.value&&query.pageNum>1){query.pageNum=1;await load();}}catch(_){if(id===requestId)error.value=true;}finally{if(id===requestId)loading.value=false;}}
async function options(){const res:any=await getOptions();projects.value=res.data.projects;}
function search(){query.pageNum=1;load();}function reset(){query.keyword='';query.projectId='';search();}function page(n:number){query.pageNum=n;load();}function size(n:number){query.pageSize=n;search();}
async function edit(id?:number){try{await options();const data=id?(await getPaper(id) as any).data:{};form.value={...defaults(),...data,isRepresentative:String(Number(data.isRepresentative)||0)};visible.value=true;await nextTick();formRef.value?.clearValidate();}catch(_){}}
function beforeClose(done:Function){if(!saving.value&&!uploading.value)done();}
async function save(){if(saving.value||uploading.value)return;const valid=await formRef.value.validate().catch(()=>false);if(!valid)return;saving.value=true;try{const data={...form.value,projectId:form.value.projectId||null};await(form.value.id?updatePaper(form.value.id,data):addPaper(data));visible.value=false;ElMessage.success('保存成功');await load();}catch(_){}finally{saving.value=false;}}
async function detail(id:number){try{const res:any=await getPaper(id);current.value=res.data;detailVisible.value=true;}catch(_){}}
async function remove(id:number){try{await ElMessageBox.confirm('确认删除此论文？','删除论文',{type:'warning'});}catch(_){return;}deleting.value=true;try{await deletePaper(id);ElMessage.success('删除成功');await load();}catch(_){}finally{deleting.value=false;}}
onMounted(async()=>{try{await options();}catch(_){}await load();});
</script>
<style scoped>.el-pagination{margin-top:18px}a{color:#409eff}.el-alert{margin-top:12px}</style>
