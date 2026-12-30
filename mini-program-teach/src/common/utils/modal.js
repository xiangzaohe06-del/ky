/**
 * Toast / Modal 便捷封装
 *
 * 统一的消息提示和确认框工具
 */

/**
 * 成功提示
 * @param {string} message
 */
export function msgSuccess(message) {
  uni.showToast({ title: message, icon: 'success' })
}

/**
 * 错误提示
 * @param {string} message
 */
export function msgError(message) {
  uni.showToast({ title: message, icon: 'error' })
}

/**
 * 普通提示（无图标）
 * @param {string} message
 */
export function msgInfo(message) {
  uni.showToast({ title: message, icon: 'none' })
}

/**
 * 警告提示
 * @param {string} message
 */
export function msgWarning(message) {
  uni.showToast({ title: message, icon: 'none' })
}

/**
 * 确认对话框
 * @param {string} message - 提示内容
 * @param {string} [title='提示'] - 标题
 * @param {Object} [options] - 额外配置
 * @returns {Promise<boolean>} true 确认，false 取消
 */
export function confirm(message, title = '提示', options = {}) {
  return new Promise((resolve) => {
    uni.showModal({
      title,
      content: message,
      showCancel: true,
      confirmText: options.confirmText || '确定',
      cancelText: options.cancelText || '取消',
      confirmColor: options.confirmColor || '#ef9736',
      success: (res) => {
        resolve(res.confirm)
      }
    })
  })
}
