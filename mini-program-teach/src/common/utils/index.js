/**
 * 工具函数统一导出
 *
 * 使用示例：
 *   import { request, get, post, msgSuccess, confirm } from '@/common/utils'
 */

// 请求
export { request, requestWithLoading, get, post, put, del } from './request'

// 登录态管理
export { getToken, setToken, removeToken, getUser, setUser, isLoggedIn } from './auth'

// 校验
export { isExternal, isHttp, isPhone, isEmpty } from './validate'

// Toast / Modal
export { msgSuccess, msgError, msgInfo, msgWarning, confirm } from './modal'
