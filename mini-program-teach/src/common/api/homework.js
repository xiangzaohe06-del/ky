import { get, post, put, del } from '@/common/utils/request'
import { getToken } from '@/common/utils/auth'

const BASE_URL = import.meta.env.VITE_APP_BASE_API || ''
function base() {
  let result = BASE_URL
  // #ifdef H5
  result = '/api/v1'
  // #endif
  return result
}
function options(publicRequest = false, receipt = '') {
  return { baseURL: base(), isToken: !publicRequest, ...(receipt ? { header: { 'Homework-Token': receipt } } : {}) }
}
const params = data => Object.fromEntries(Object.entries(data || {}).filter(([, value]) => value !== '' && value !== undefined && value !== null))
export const listHomework = data => get('/homework/list', params(data), options())
export const publishHomework = data => post('/homework', data, options())
export const editHomework = (id, data) => put(`/homework/${id}`, data, options())
export const homeworkDetail = (id, data) => get(`/homework/${id}`, params(data), options())
export const homeworkWork = (id, recordId) => get(`/homework/${id}/submissions/${recordId}`, undefined, options())
export const changeHomeworkState = (id, action) => post(`/homework/${id}/state/${action}`, undefined, options())
export const reviewHomework = (id, recordId, data) => post(`/homework/${id}/submissions/${recordId}/review`, data, options())
export const returnHomework = (id, recordId, data) => post(`/homework/${id}/submissions/${recordId}/return`, data, options())
export const resetHomeworkAccess = (id, recordId, feedback) => post(`/homework/${id}/submissions/${recordId}/reset-access`, { feedback }, options())
export const publicHomeworkInfo = code => get('/homework/public/info', { code }, options(true))
export const accessHomework = data => post('/homework/public/access', data, options(true))
export const submitHomework = data => post('/homework/public/submit', data, options(true))
export const deleteHomeworkFile = (id, receipt = '') => del(receipt ? `/homework/public/file/${id}` : `/homework/files/${id}`, options(!!receipt, receipt))
export const homeworkStates = { open: '收交中', late: '接收补交', closed: '已关闭', cancelled: '已取消' }
export const workStates = { pending: '未提交', submitted: '待批改', reviewed: '已批改', returned: '退回修改' }
export const homeworkTime = value => value ? String(value).replace('T', ' ').slice(0, 19) : '未填写'
export const stagedFile = file => file.staged === true || Number(file.staged) === 1
export function homeworkShareLink(code) {
  let origin = import.meta.env.VITE_STUDENT_SHARE_ORIGIN || import.meta.env.VITE_ATTENDANCE_SHARE_ORIGIN || ''
  // #ifdef H5
  if (!origin) origin = window.location.origin
  // #endif
  return origin ? origin.replace(/\/$/, '') + '/#/pages/homework-submit/index?code=' + encodeURIComponent(code) : ''
}
function receiptKey(code, studentNo) { return 'homework_receipt_' + code.trim().toUpperCase() + '_' + studentNo.trim().toUpperCase() }
export function savedHomeworkReceipt(code, studentNo) { try { return uni.getStorageSync(receiptKey(code, studentNo)) || '' } catch { return '' } }
export function saveHomeworkReceipt(code, studentNo, token) { try { uni.setStorageSync(receiptKey(code, studentNo), token); return true } catch { return false } }
export function clearHomeworkReceipt(code, studentNo) { try { uni.removeStorageSync(receiptKey(code, studentNo)) } catch { /* 本机存储不可用 */ } }

export function chooseHomeworkFile() {
  return new Promise((resolve, reject) => {
    const success = result => resolve(result.tempFiles[0])
    const extension = ['pdf', 'txt', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'png', 'jpg', 'jpeg', 'zip']
    // #ifdef H5
    uni.chooseFile({ count: 1, type: 'all', extension, success, fail: reject })
    // #endif
    // #ifdef MP-WEIXIN
    uni.showActionSheet({ itemList: ['选择聊天文件', '从相册选择图片'], success: result => {
      if (result.tapIndex === 0) uni.chooseMessageFile({ count: 1, type: 'file', extension, success, fail: reject })
      else uni.chooseImage({ count: 1, sizeType: ['compressed'], success: image => resolve({ path: image.tempFilePaths[0], size: image.tempFiles[0].size }), fail: reject })
    }, fail: reject })
    // #endif
  })
}
export function uploadHomeworkFile(filePath, receipt = '') {
  return new Promise((resolve, reject) => {
    uni.uploadFile({ url: base() + (receipt ? '/homework/public/upload' : '/homework/files'), filePath, name: 'file',
      header: receipt ? { 'Homework-Token': receipt } : { 'Auth-Token': getToken() || '' },
      success(result) { try { const data = JSON.parse(result.data); if (result.statusCode !== 200 || data.code !== 200) throw new Error(data.msg || '附件上传失败'); resolve(data.data) } catch (error) { reject(error) } }, fail: reject })
  })
}
export async function downloadHomeworkFile(file, receipt = '') {
  const url = base() + (receipt ? `/homework/public/file/${file.id}` : `/homework/files/${file.id}`)
  const header = receipt ? { 'Homework-Token': receipt } : { 'Auth-Token': getToken() || '' }
  // #ifdef H5
  const response = await fetch(url, { headers: header })
  if ((response.headers.get('content-type') || '').includes('application/json')) { const data = await response.json(); throw new Error(data.msg || '附件下载失败') }
  if (!response.ok) throw new Error('附件下载失败')
  const link = document.createElement('a'), objectUrl = URL.createObjectURL(await response.blob())
  link.href = objectUrl; link.download = file.name; document.body.appendChild(link); link.click(); link.remove()
  setTimeout(() => URL.revokeObjectURL(objectUrl), 30000)
  return
  // #endif
  // #ifndef H5
  return new Promise((resolve, reject) => uni.downloadFile({ url, header, success: result => {
    if (result.statusCode !== 200) { reject(new Error('附件下载失败')); return }
    if (['png', 'jpg', 'jpeg'].includes(file.extension)) { uni.previewImage({ urls: [result.tempFilePath] }); resolve(); return }
    const fileType = ['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'].includes(file.extension) ? file.extension : undefined
    uni.openDocument({ filePath: result.tempFilePath, ...(fileType ? { fileType } : {}), showMenu: true, success: resolve, fail: () => reject(new Error('当前端无法预览该文件，请通过学生网页或老师网页下载')) })
  }, fail: () => reject(new Error('附件下载失败')) }))
  // #endif
}
