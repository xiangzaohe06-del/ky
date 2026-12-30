/**
 * 岗位管理 API
 * 后端：java-teach (SysPostController)
 */
import { get } from '@/common/utils/request'

/**
 * 分页查询岗位列表
 * @param {Object} params - { pageNum, pageSize }
 * @returns {Promise<{ total: number, pageNum: number, pageSize: number, data: Array<{ postId, postName, postCode, sort, status, remark, createBy, updateBy, create_time, update_time }> }>}
 */
export function getPostList(params) {
  return get('/system/post/list', params)
}
