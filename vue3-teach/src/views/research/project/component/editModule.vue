<template>
  <el-dialog v-model="visible" :title="form.Id ? '编辑项目' : '新增项目'" width="760px" :close-on-click-modal="false" :before-close="beforeClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="项目编号" prop="PrjCode"><el-input v-model="form.PrjCode" maxlength="100" /></el-form-item>
      <el-form-item label="项目名称" prop="PrjName"><el-input v-model="form.PrjName" maxlength="100" /></el-form-item>
      <el-form-item label="项目类别" prop="PrjType"><el-select v-model="form.PrjType"><el-option v-for="(name,i) in categories" :key="i" :label="name" :value="i+1" /></el-select></el-form-item>
      <el-form-item label="负责人" prop="LeaderId"><el-select v-model="form.LeaderId" filterable placeholder="选择系统用户"><el-option v-for="user in leaders" :key="user.id" :label="user.name" :value="user.id" /></el-select></el-form-item>
      <el-form-item label="开始日期" prop="StartDate"><el-date-picker v-model="form.StartDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="结束日期" prop="EndDate"><el-date-picker v-model="form.EndDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
      <el-form-item label="预算（元）" prop="Money"><el-input-number v-model="form.Money" :precision="2" :min="0" :max="9999999999.99" /></el-form-item>
      <el-form-item label="项目状态" prop="PrjStatus"><el-select v-model="form.PrjStatus"><el-option v-for="s in statuses" :key="s" :label="s" :value="s" /></el-select></el-form-item>
      <el-form-item label="项目描述"><el-input v-model="form.PrjDesc" type="textarea" maxlength="2000" show-word-limit /></el-form-item>
      <el-form-item label="项目附件"><ResearchUpload v-model="form.Attachment" @busy="uploading=$event" /></el-form-item>
      <el-form-item label="备注"><el-input v-model="form.Remark" type="textarea" maxlength="1000" /></el-form-item>
    </el-form>
    <template #footer><el-button :disabled="saving || uploading" @click="visible=false">取消</el-button><el-button type="primary" :loading="saving" :disabled="uploading" @click="save">保存</el-button></template>
  </el-dialog>
</template>
<script setup lang="ts">
import { ref, nextTick } from 'vue';
import { ElMessage } from 'element-plus';
import ResearchUpload from '/@/components/researchUpload/index.vue';
import { categories, statuses, getOptions } from '/@/api/research/shared';
import { addProject, updateProject, getProject } from '/@/api/research/project';
const emit = defineEmits(['saved']);
const defaults = () => ({ Id: null, PrjCode: '', PrjName: '', PrjType: null, LeaderId: null, StartDate: '', EndDate: '', Money: 0, PrjStatus: '进行中', PrjDesc: '', Attachment: '', Remark: '' });
const form = ref<any>(defaults()), visible = ref(false), saving = ref(false), uploading = ref(false), formRef = ref<any>(), leaders = ref<any[]>([]);
const required = (label: string) => [{ required: true, message: `请填写${label}`, trigger: 'change' }];
const rules = {
  PrjCode: required('项目编号'), PrjName: required('项目名称'), PrjType: required('项目类别'), LeaderId: required('负责人'),
  StartDate: required('开始日期'), PrjStatus: required('项目状态'), Money: required('预算'),
  EndDate: [...required('结束日期'), { validator: (_: any, value: string, cb: Function) => cb(value && form.value.StartDate && value < form.value.StartDate ? new Error('结束日期不能早于开始日期') : undefined), trigger: 'change' }]
};
async function openDialog(row?: any) {
  if (saving.value || uploading.value) return;
  try {
    const options: any = await getOptions(); leaders.value = options.data.leaders;
    const data: any = row?.Id ? (await getProject(row.Id) as any).data : {};
    form.value = { ...defaults(), ...data, StartDate: data.StartDate?.slice(0,10) || '', EndDate: data.EndDate?.slice(0,10) || '' };
    visible.value = true; await nextTick(); formRef.value?.clearValidate();
  } catch (_) {}
}
function beforeClose(done: Function) { if (!saving.value && !uploading.value) done(); }
async function save() {
  if (saving.value || uploading.value) return;
  const valid = await formRef.value.validate().catch(() => false); if (!valid) return;
  saving.value = true;
  try { await (form.value.Id ? updateProject(form.value) : addProject(form.value)); ElMessage.success('保存成功'); visible.value = false; emit('saved'); }
  catch (_) {} finally { saving.value = false; }
}
defineExpose({ openDialog });
</script>
