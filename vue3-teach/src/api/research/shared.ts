import request from '/@/utils/request';
import { store } from '/@/store/index';

export const statuses = ['进行中', '已结题', '延期', '终止'];
export const categories = ['国家级', '省部级', '横向', '校级', '其他'];
export const categoryName = (value: any) => categories[Number(value) - 1] || '未分类';
export function can(permission: string) {
  const info = store.state.userInfos.userInfos as any;
  const permissions = info.authBtnList || [];
  return permissions.includes('*:*:*') || permissions.includes(permission);
}
export function getOptions() { return request.get('/research/projects/options'); }
export function getDashboard() { return request.get('/research/dashboard'); }
export function uploadFile(file: File) {
  const form = new FormData(); form.append('file', file);
  return request.post('/common/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } });
}
export function fileUrl(path: string) {
  if (!path || !path.startsWith('/profile/upload/') || path.includes('..') || path.includes('\\') || /[\x00-\x1F]/.test(path)) return '';
  const encoded = path.split('/').map(part => encodeURIComponent(part)).join('/');
  return `${String(import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')}${encoded}`;
}
export function downloadExport(name: string) {
  window.open(`${String(import.meta.env.VITE_API_URL).replace(/\/$/, '')}/common/download?fileName=${encodeURIComponent(name)}&delete=true`, '_blank', 'noopener');
}
