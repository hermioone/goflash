import { commonRequest } from './axios';

export async function getPermissionsList(data: any) {
  const response = await commonRequest.get('/api/manage/rbac/permissions', { params: data });
  return response.data;
}

export async function addPermissionsList(data: any) {
  const response = await commonRequest.post('/api/manage/rbac/permissions', data);
  return response.data;
}

export async function deleteDealsList(data: any) {
  const response = await commonRequest.delete(`/api/manage/rbac/roles/`, { data: data });
  return response.data;
}

export async function updateDealsList(data: any) {
  const response = await commonRequest.patch(`/api/manage/rbac/roles/`, data);
  return response.data;
}
