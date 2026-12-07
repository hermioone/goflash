import { commonRequest } from './axios';

export async function getMedia(item: string, exp: string) {
  const response = await commonRequest.get(`/api/medias/images/${item}${exp}`);
  return response;
}

export async function uploadMedia(data:any):Promise<any>{
  const res = await commonRequest.post(`/api/manage/shop/brands/logo`,data)
  return res;
}