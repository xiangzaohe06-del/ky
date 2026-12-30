import { get, put } from '@/common/utils/request'
function options(extra = {}) {
  const result = { ...extra }
  // #ifdef H5
  result.baseURL = '/api/v1'
  // #endif
  return result
}
export const getProfile = () => get('/system/user/profile', undefined, options({ unwrap: false }))
export const updateProfile = data => put('/system/user/profile', data, options())
export const updatePassword = data => put('/system/user/profile/updatePwd', data, options())
