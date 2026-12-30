/**
 * 登录态管理
 * 基于 uni-app Storage API 的 token / 用户信息存取
 */

const TOKEN_KEY = 'app_token'
const USER_KEY = 'app_user'

/**
 * 获取 token
 */
export function getToken() {
  try {
    return uni.getStorageSync(TOKEN_KEY) || null
  } catch (e) {
    console.error('读取 token 失败', e)
    return null
  }
}

/**
 * 设置 token
 */
export function setToken(token) {
  try {
    uni.setStorageSync(TOKEN_KEY, token)
  } catch (e) {
    console.error('存储 token 失败', e)
  }
}

/**
 * 移除 token
 */
export function removeToken() {
  try {
    uni.removeStorageSync(TOKEN_KEY)
  } catch (e) {
    console.error('移除 token 失败', e)
  }
}

/**
 * 获取当前登录用户信息
 */
export function getUser() {
  try {
    return uni.getStorageSync(USER_KEY) || null
  } catch (e) {
    return null
  }
}

/**
 * 保存当前登录用户信息
 */
export function setUser(user) {
  try {
    uni.setStorageSync(USER_KEY, user)
  } catch (e) {
    console.error('存储用户信息失败', e)
  }
}

/**
 * 是否已登录（仅检查本地 token 是否存在）
 */
export function isLoggedIn() {
  return !!getToken()
}
