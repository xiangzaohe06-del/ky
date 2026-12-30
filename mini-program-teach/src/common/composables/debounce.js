/**
 * 防抖 / 节流
 *
 * 使用示例：
 *   import { debounce, throttle } from '@/common/composables/debounce'
 *
 *   const onSearch = debounce((keyword) => {
 *     fetchResults(keyword)
 *   }, 300)
 *
 *   const onScroll = throttle(() => {
 *     handleScroll()
 *   }, 100)
 */

/**
 * 防抖：在连续调用时，只执行最后一次，延迟 wait 毫秒后执行
 * @param {Function} fn
 * @param {number} [wait=300] - 延迟毫秒
 * @returns {Function}
 */
export function debounce(fn, wait = 300) {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
      timer = null
    }, wait)
  }
}

/**
 * 节流：在连续调用时，每 wait 毫秒最多执行一次
 * @param {Function} fn
 * @param {number} [wait=100] - 间隔毫秒
 * @returns {Function}
 */
export function throttle(fn, wait = 100) {
  let lastTime = 0
  return function (...args) {
    const now = Date.now()
    if (now - lastTime >= wait) {
      lastTime = now
      fn.apply(this, args)
    }
  }
}
