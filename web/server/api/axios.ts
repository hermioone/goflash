import Axios from 'axios';
import message from '../../components/Message';
import { isDev } from '../../utils';
const getBaseURL = () => {
  if (typeof window === 'undefined' && process.env.INTERNAL_API_HOST) {
    return process.env.INTERNAL_API_HOST;
  }
  return process.env.NEXT_PUBLIC_API_HOST;
};

export const commonRequest = Axios.create({
    baseURL: getBaseURL(),
    timeout: 8000,
    withCredentials: !isDev(),
});

commonRequest.interceptors.request.use(
  config => {
    config.baseURL = getBaseURL();
    if (typeof window !== 'undefined' && 'localStorage' in window) {
      const token = localStorage.getItem('token');
      if (token && config.url && config.url.indexOf('auth') === -1) { //判断token是否存在
        config.headers.Authorization = `Bearer ${token}`;  //将token设置成请求头
      }
    }
    return config;
  },
  err => {
    return Promise.reject(err);
  }
);

commonRequest.interceptors.response.use(function (response) {
    return response;
}, function (error) {
  if ('document' in global) {
    // message.error({content: error?.response?.data?.message[0]})

  }
  return Promise.reject(error);
});