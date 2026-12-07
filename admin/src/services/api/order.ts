import { commonRequest } from './axios';

export async function getList(data?: any) {
    const response = await commonRequest.get('/api/manage/shop/orders', { params: data });
    return response.data;
}

export async function exportOrder(data){
    const response = await commonRequest(
        {
            url: '/api/manage/shop/orders/export',
            method: 'get',
            params: data,
            headers: { responseType: 'blob'  },
            responseType: 'blob'

        }
    );
    return response;
}

// '/api/manage/shop/orders/export',
// { params: data,headers: { responseType: 'arrayBuffer' } }