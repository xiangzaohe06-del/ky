/**
 * 认证 API
 * 后端：java-teach (LoginController)
 */
import { post, get } from '@/common/utils/request'

/**
 * 获取图形验证码
 * @returns {Promise<{ base64Captcha: string, captchaId: string }>}
 */
export function getCaptcha() {
  return get('/system/user/getCaptcha', undefined, { isToken: false, unwrap: false })
}

/**
 * 登录
 * @param {Object} data - { username, password, captcha, captchaId }
 * @returns {Promise<{ token: string, user: Object }>} LoginResData
 */
export function login(data) {
  return post('/system/user/login', data, { isToken: false })
}
