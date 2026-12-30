/**
 * 校验工具
 */

/**
 * 判断是否为外部链接
 * @param {string} path
 * @returns {boolean}
 */
export function isExternal(path) {
  return /^(https?:|mailto:|tel:)/.test(path)
}

/**
 * 判断是否为 HTTP/HTTPS 链接
 * @param {string} url
 * @returns {boolean}
 */
export function isHttp(url) {
  return /^https?:/.test(url)
}

/**
 * 判断是否为有效的手机号
 * @param {string} phone
 * @returns {boolean}
 */
export function isPhone(phone) {
  return /^1[3-9]\d{9}$/.test(phone)
}

/**
 * 判断是否为空值
 * @param {*} value
 * @returns {boolean}
 */
export function isEmpty(value) {
  if (value === null || value === undefined || value === '') return true
  if (Array.isArray(value) && value.length === 0) return true
  if (typeof value === 'object' && Object.keys(value).length === 0) return true
  return false
}
