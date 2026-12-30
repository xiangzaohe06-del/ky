<template>
  <div>
    <input ref="input" type="file" :accept="pdfOnly ? '.pdf' : '.pdf,.doc,.docx,.xls,.xlsx,.png,.jpg,.jpeg,.zip'" :disabled="busy" @change="upload" />
    <span v-if="busy">正在上传…</span>
    <div v-if="modelValue"><a :href="fileUrl(modelValue)" target="_blank" rel="noopener">查看已上传文件</a><el-button type="text" :disabled="busy" @click="$emit('update:modelValue', '')">移除</el-button></div>
    <small>单个文件不超过 10 MB{{ pdfOnly ? '，仅支持 PDF' : '，支持 PDF、Office、图片和 ZIP' }}</small>
  </div>
</template>
<script setup lang="ts">
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { fileUrl, uploadFile } from '/@/api/research/shared';
const props = defineProps({ modelValue: { type: String, default: '' }, pdfOnly: Boolean });
const emit = defineEmits(['update:modelValue', 'busy']);
const busy = ref(false), input = ref<any>(null);
async function upload(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0];
  if (!file) return;
  const allowed = props.pdfOnly ? /\.pdf$/i : /\.(pdf|doc|docx|xls|xlsx|png|jpg|jpeg|zip)$/i;
  if (!allowed.test(file.name) || file.size > 10 * 1024 * 1024) { ElMessage.error('文件类型不支持或超过 10 MB'); input.value.value = ''; return; }
  busy.value = true; emit('busy', true);
  try { const response: any = await uploadFile(file); emit('update:modelValue', response.fileName); ElMessage.success('上传成功，保存表单后生效'); }
  catch (_) { /* The shared interceptor displays the error. */ }
  finally { busy.value = false; emit('busy', false); input.value.value = ''; }
}
</script>
<style scoped>small{display:block;color:#909399;line-height:1.6}a{color:#409eff;margin-right:12px}</style>
