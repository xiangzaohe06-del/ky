import request from '/@/utils/request';
const base = '/research/projects';
export function listProject(query: any) {
  const { PrjName, PrjCode, PrjStatus, PrjType, ...params } = query;
  return request.get(`${base}/list`, { params: { ...params, prjName: PrjName ?? params.prjName, prjCode: PrjCode ?? params.prjCode, prjStatus: PrjStatus ?? params.prjStatus, prjType: PrjType ?? params.prjType } });
}
export const getProject = (id: number) => request.get(`${base}/${id}`);
export const projectPapers = (id: number, pageNum = 1) => request.get(`${base}/${id}/papers`, { params: { pageNum, pageSize: 10 } });
export const addProject = (data: any) => request.post(base, data);
export const updateProject = (data: any) => request.put(`${base}/${data.Id}`, data);
export const delProject = (ids: number[]) => request.delete(base, { data: ids });
export const exportProject = (params: any) => request.get(`${base}/export`, { params });
