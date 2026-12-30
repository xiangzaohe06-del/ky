/**
 * HTTP 请求封装
 *
 * 基于 uni.request 的 Promise 封装，提供类似 axios 拦截器的使用体验。
 *
 * 功能：
 * - 自动注入 Java 后端使用的 Auth-Token
 * - 统一响应解包（code === 200 返回 data，否则提示错误）
 * - 401 自动跳转登录页
 * - 网络异常统一处理
 *
 * 使用示例：
 *   import { request } from '@/common/utils/request'
 *
 *   // GET 请求
 *   const list = await request({ url: '/api/users', method: 'GET', data: { page: 1 } })
 *
 *   // POST 请求
 *   const result = await request({ url: '/api/users', method: 'POST', data: { name: 'test' } })
 */

import { getToken, removeToken } from './auth'

const BASE_URL = import.meta.env.VITE_APP_BASE_API || ''
const TIMEOUT = 30000

// 小程序端 Cookie 存储（H5 由浏览器自动管理）
// #ifdef MP-WEIXIN
let cookieStore = ''
// #endif

/**
 * 发起请求
 * @param {Object} options - 请求配置
 * @param {string} options.url - 请求路径（相对于 BASE_URL）
 * @param {string} [options.method='GET'] - 请求方法
 * @param {Object} [options.data] - 请求参数
 * @param {Object} [options.header] - 自定义请求头
 * @param {boolean} [options.isToken=true] - 是否携带 token
 * @param {boolean} [options.showError=true] - 是否自动显示错误提示
 * @param {boolean} [options.unwrap=true] - 是否返回响应的 data（验证码字段位于顶层时设为 false）
 * @returns {Promise<any>} 解包后的响应数据
 */
export function request(options = {}) {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    isToken = true,
    showError = true,
    unwrap = true,
    timeout = TIMEOUT,
    baseURL = BASE_URL
  } = options

  // 请求拦截：注入 token
  if (isToken) {
    const token = getToken()
    if (token) {
      header['Auth-Token'] = token
    }
  }

  // 设置默认 Content-Type
  if (!header['Content-Type'] && !header['content-type']) {
    header['Content-Type'] = 'application/json'
  }

  // 小程序端手动维护 Cookie（后端验证码依赖 Session）
  // #ifdef MP-WEIXIN
  if (cookieStore) {
    header['Cookie'] = cookieStore
  }
  // #endif

  const requestData = data

  return new Promise((resolve, reject) => {
    uni.request({
      url: baseURL + url,
      method,
      data: requestData,
      header,
      timeout,
      success: (res) => {
        // 响应拦截：统一处理
        const { statusCode, data: resData } = res

        // 小程序端保存 Cookie（Session）
        // #ifdef MP-WEIXIN
        const cookies = res.cookies || (res.header && res.header['Set-Cookie'])
        if (Array.isArray(cookies) && cookies.length) {
          cookieStore = cookies.join('; ')
        } else if (typeof cookies === 'string' && cookies) {
          cookieStore = cookies
        }
        // #endif

        // HTTP 状态码检查
        if (statusCode === 401) {
          removeToken()
          uni.showModal({
            title: '提示',
            content: '登录已过期，请重新登录',
            showCancel: false,
            success: () => {
              uni.reLaunch({ url: '/pages/login/index' })
            }
          })
          reject(new Error('登录已过期'))
          return
        }

        if (statusCode === 500) {
          if (showError) {
            uni.showToast({ title: '服务器错误，请稍后再试', icon: 'none' })
          }
          reject(new Error('服务器错误'))
          return
        }

        if (statusCode !== 200) {
          const msg = (resData && resData.message) || `请求失败(${statusCode})`
          if (showError) {
            uni.showToast({ title: msg, icon: 'none' })
          }
          reject(new Error(msg))
          return
        }

        // 解包：后端统一返回 { code, msg, data }
        if (resData && typeof resData.code !== 'undefined') {
          if (resData.code === 200) {
            resolve(unwrap ? resData.data : resData)
          } else if (resData.code === 401) {
            removeToken()
            uni.showModal({
              title: '提示',
              content: resData.msg || '登录已过期，请重新登录',
              showCancel: false,
              success: () => {
                uni.reLaunch({ url: '/pages/login/index' })
              }
            })
            reject(new Error(resData.msg || '登录已过期'))
          } else {
            if (showError) {
              uni.showToast({ title: resData.msg || '操作失败', icon: 'none' })
            }
            reject(new Error(resData.msg || '操作失败'))
          }
          return
        }

        // 无 code 字段则直接返回原始数据
        resolve(resData)
      },
      fail: (err) => {
        if (showError) {
          uni.showToast({ title: '网络连接异常', icon: 'none' })
        }
        reject(err)
      }
    })
  })
}

/**
 * 带 loading 提示的请求
 * @param {Object} options - 同 request()，额外支持 loadingText
 * @param {string} [options.loadingText] - loading 提示文字
 * @returns {Promise<any>}
 */
export function requestWithLoading(options = {}) {
  const { loadingText, ...rest } = options
  if (loadingText) {
    uni.showLoading({ title: loadingText, mask: true })
  }
  return request(rest).finally(() => {
    if (loadingText) {
      uni.hideLoading()
    }
  })
}

// 便捷方法
export function get(url, params, options = {}) {
  return request({ ...options, url, method: 'GET', data: params })
}

export function post(url, data, options = {}) {
  return request({ ...options, url, method: 'POST', data })
}

export function put(url, data, options = {}) {
  return request({ ...options, url, method: 'PUT', data })
}

export function del(url, options = {}) {
  return request({ ...options, url, method: 'DELETE' })
}
