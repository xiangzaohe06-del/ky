import request from '/@/utils/request';
const base='/academic/paper';
export const listPapers=(params:any)=>request.get(`${base}/list`,{params});
export const getPaper=(id:number)=>request.get(`${base}/${id}`);
export const addPaper=(data:any)=>request.post(base,data);
export const updatePaper=(id:number,data:any)=>request.put(`${base}/${id}`,data);
export const deletePaper=(id:number)=>request.delete(`${base}/${id}`);
