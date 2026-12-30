import { get, post, put, del } from '@/common/utils/request'
import { getToken } from '@/common/utils/auth'

export const RESOURCE_TYPES = ['paper', 'patent', 'copyright', 'course', 'schedule', 'student']
export function resourceApi(type) {
  if (!RESOURCE_TYPES.includes(type)) throw new Error('不支持的功能')
  const base = `/academic/${type}`
  return {
    metadata: () => get(`${base}/metadata`),
    list: (params = {}) => get(`${base}/list`, Object.fromEntries(
      Object.entries(params).filter(([, value]) => value !== undefined && value !== null && value !== '')
    )),
    detail: id => get(`${base}/${id}`),
    add: data => post(base, data),
    update: (id, data) => put(`${base}/${id}`, data),
    remove: id => del(`${base}/${id}`)
  }
}

const BASE_URL = import.meta.env.VITE_APP_BASE_API || ''
export function uploadAcademicFile(filePath) {
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: BASE_URL + '/common/upload', filePath, name: 'file',
      header: { 'Auth-Token': getToken() || '' },
      success(res) {
        try {
          const data = JSON.parse(res.data)
          if (res.statusCode !== 200 || data.code !== 200) throw new Error(data.msg || '上传失败，请重新登录后重试')
          resolve({ fileUrl: data.fileName, fileName: data.originalFilename })
        } catch (error) { reject(error) }
      },
      fail: reject
    })
  })
}

export function previewAcademicFile(fileUrl) {
  const url = fileUrl.startsWith('/') ? BASE_URL + fileUrl : fileUrl
  if (!url) return Promise.reject(new Error('暂无课表文件，请先上传'))
  if (/\.(png|jpe?g|gif|webp)(\?|$)/i.test(url)) {
    uni.previewImage({ urls: [url] })
    return Promise.resolve()
  }
  // #ifdef H5
  window.open(url, '_blank', 'noopener,noreferrer')
  return Promise.resolve()
  // #endif
  // #ifndef H5
  return new Promise((resolve, reject) => {
    uni.downloadFile({
      url, header: { 'Auth-Token': getToken() || '' },
      success(res) {
        if (res.statusCode !== 200) { reject(new Error('文件不存在或无法下载，请重新上传')); return }
        uni.openDocument({ filePath: res.tempFilePath, showMenu: true, success: resolve,
          fail: () => reject(new Error('无法预览该文件，请上传 PDF、图片或 Office 文件')) })
      },
      fail: () => reject(new Error('文件下载失败，请检查文件地址或重新上传'))
    })
  })
  // #endif
}
