import { commonRequest } from './axios';

export async function getDealsList(data: any) {
  const response = await commonRequest.get('/api/manage/shop/deals', { params: data });
  return response.data;
}
export async function addDealsList(data: any) {
  const response = await commonRequest.post(`/api/manage/shop/deals`, data);
  return response.data;
}

export async function updateDealsList(data: any) {
  const response = await commonRequest.patch(`/api/manage/shop/deals`, data);
  return response.data;
}

export async function deleteDealsList(data: any) {
  const response = await commonRequest.delete(`/api/manage/shop/deals`, { data: data });
  return response.data;
}

export async function getDealDetail(id: any) {
  const response = await commonRequest.get(`/api/manage/shop/deals/${id}`);
  return response.data;
}
