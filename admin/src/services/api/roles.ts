import { commonRequest } from './axios';

export async function getRolesList(data: any) {
  const response = await commonRequest.get('/api/manage/rbac/roles', { params: data });
  return response.data;
}
export async function addDealsList(data: any) {
  const response = await commonRequest.post(`/api/manage/rbac/roles`, data);
  return response.data;
}

export async function updateDealsList(data: any) {
  const response = await commonRequest.patch(`/api/manage/rbac/roles/`, data);
  return response.data;
}

export async function deleteDealsList(id: any) {
  const response = await commonRequest.delete(`/api/manage/rbac/roles/${id}`);
  return response.data;
}

export async function getDealDetail(id: any) {
  const response = await commonRequest.get(`/api/manage/rbac/roles/${id}`);
  return response.data;
}
