/**
 * Loading 状态管理
 *
 * 使用示例：
 *   const { loading, withLoading } = useLoading()
 *
 *   // 方式一：手动控制
 *   loading.value = true
 *   await fetchData()
 *   loading.value = false
 *
 *   // 方式二：自动包裹
 *   await withLoading(async () => {
 *     await fetchData()
 *   })
 */

import { ref } from 'vue'

export function useLoading(initialValue = false) {
  const loading = ref(initialValue)

  /**
   * 自动包裹异步操作，管理 loading 状态
   * @param {Function} fn - 异步函数
   * @returns {Promise<any>} fn 的返回值
   */
  async function withLoading(fn) {
    loading.value = true
    try {
      return await fn()
    } finally {
      loading.value = false
    }
  }

  return { loading, withLoading }
}
