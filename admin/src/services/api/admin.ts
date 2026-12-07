import { commonRequest } from './axios';

export async function getAdminList(data?: any) {
  const response = await commonRequest.get('/admin/adminAccount', { params: data });
  return response.data;
}
export async function putAdmin(data?: any) {
  const response = await commonRequest.put(`/admin/adminAccount/${data.id}`, data);
  return response.data;
}
export async function editPassword(data?: any) {
  const response = await commonRequest.patch(`/admin/adminAccount/modifyPassword/${data.id}`, data);
  return response.data;
}
export async function addAdmin(data: any) {
  const response = await commonRequest.post('/admin/adminAccount', data);
  return response.data;
}
export async function deleteAdmin(id: any) {
  const response = await commonRequest.delete(`/admin/adminAccount/${id}`);
  return response.data;
}

