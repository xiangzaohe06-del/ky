/**
 * 科研项目 API
 * 后端：java-teach (ProjectController)
 */
import { get } from '@/common/utils/request'

/**
 * 分页查询项目列表（支持按名称/编号/状态查询）
 * @param {Object} params - { pageNum, pageSize, PrjName?, PrjCode?, PrjStatus? }
 * @returns {Promise<{ total: number, pageNum: number, pageSize: number, data: Array }>}
 */
export function getProjectList(params = {}) {
  const { PrjName, PrjCode, PrjStatus, ...query } = params
  const filters = {
    ...query,
    prjName: PrjName ?? query.prjName,
    prjCode: PrjCode ?? query.prjCode,
    prjStatus: PrjStatus ?? query.prjStatus
  }
  // uni.request 会把 undefined 序列化成字符串，未填写的条件必须省略。
  const data = Object.fromEntries(
    Object.entries(filters).filter(([, value]) => value !== undefined && value !== null && value !== '')
  )
  return get('/research/Project/list', data)
}
