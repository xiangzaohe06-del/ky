import { get, post, put } from '@/common/utils/request'

const params = input => Object.fromEntries(Object.entries(input || {}).filter(([, value]) => value !== undefined && value !== null && value !== ''))
export const listAttendance = input => get('/attendance/list', params(input))
export const attendanceClasses = () => get('/attendance/classes')
export const publishAttendance = input => post('/attendance', input)
export const attendanceDetail = (id, input) => get(`/attendance/${id}`, params(input))
export const closeAttendance = id => post(`/attendance/${id}/close`)
export const cancelAttendance = id => post(`/attendance/${id}/cancel`)
export const correctAttendance = (id, recordId, input) => put(`/attendance/${id}/records/${recordId}`, input)
function publicOptions() {
  const options = { isToken: false }
  // #ifdef H5
  options.baseURL = '/api/v1'
  // #endif
  return options
}
export const publicAttendanceInfo = code => get('/attendance/public/info', { code }, publicOptions())
export const submitAttendance = input => post('/attendance/public/checkin', input, publicOptions())
export const attendanceStatus = { pending: '未签到', present: '已签到', late: '迟到', leave: '请假', absent: '缺勤' }
export const attendanceState = { open: '签到中', closed: '已结束', cancelled: '已取消' }
export function attendanceTime(value) { return value ? String(value).replace('T', ' ').slice(0, 19) : '未填写' }
export function attendanceShareLink(code) {
  let origin = import.meta.env.VITE_ATTENDANCE_SHARE_ORIGIN || ''
  // #ifdef H5
  if (!origin) origin = window.location.origin
  // #endif
  return origin ? origin.replace(/\/$/, '') + '/#/pages/checkin/index?code=' + encodeURIComponent(code) : ''
}
