import { commonRequest } from './axios';

/** 品牌 */

export async function getList(data?: any) {
  const response = await commonRequest.get('/api/manage/shop/brands', { params: data });
  return response.data;
}
export async function add(data?: any) {
  const response = await commonRequest.post('/api/manage/shop/brands', data);
  return response.data;
}
export async function put(data: any) {
  const response = await commonRequest.patch(`/api/manage/shop/brands`, data);
  return response.data;
}
export async function deleteItem(data: any) {
  const response = await commonRequest.delete(`/api/manage/shop/brands`, { data: data });
  return response.data;
}
export async function uploadImg(file: File) {
  const response = await commonRequest.post('/api/manage/shop/brands/upload', file);
  return response.data;
}
