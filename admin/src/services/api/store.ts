import { commonRequest } from './axios';

/** 联盟 */

export async function getStoreList(data?: any) {
  const response = await commonRequest.get('/api/manage/shop/stores', { params: data });
  return response.data;
}
export async function addStore(data?: any) {
  const response = await commonRequest.post('/api/manage/shop/stores', data);
  return response.data;
}
export async function putStore(data: any) {
  const response = await commonRequest.patch(`/api/manage/shop/stores`, data);
  return response.data;
}
export async function deleteStore(id: any) {
  const response = await commonRequest.delete(`/api/manage/shop/stores`, { data: id });
  return response.data;
}

export async function uploadMedia(data: any): Promise<any> {
  const res = await commonRequest.post(`/api/manage/shop/stores/logo`, data);
  return res;
}
