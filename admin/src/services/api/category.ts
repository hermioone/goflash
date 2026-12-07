import { commonRequest } from './axios';

export async function getCategoryList(data?: any) {
  const response = await commonRequest.get('/api/manage/shop/categories', { params: data });
  return response.data;
}
export async function putCategoryList(data?: any) {
  const response = await commonRequest.patch(`/api/manage/shop/categories`, data);
  return response.data;
}
export async function addCategory(data: any) {
  const response = await commonRequest.post('/api/manage/shop/categories', data);
  return response.data;
}
export async function deleteCategory(data: any) {
  const response = await commonRequest.delete(`/api/manage/shop/categories`, { data: data });
  return response.data;
}
