import Axios from 'axios';
// import message from '../../components/Message';
import { isDev } from '@/utils';
import { history } from '@umijs/max';

export const commonRequest = Axios.create({
  baseURL: SITE_URL,
  timeout: 8000,
  withCredentials: false,
});
const loginPath = '/user/login';

commonRequest.interceptors.request.use(
  (config) => {
    if ('localStorage' in global) {
      const token = localStorage.getItem('token');
      if (token) {
        //判断token是否存在
        config.headers.Authorization = `Bearer ${token}`; //将token设置成请求头
      }
    }
    return config;
  },
  (err) => {
    return Promise.reject(err);
  },
);

commonRequest.interceptors.response.use(
  function (response) {
    return response;
  },
  function (error) {
    if ('document' in global) {
      // message.error({content: error?.response?.data?.message[0]})
    }
    /** 全局拦截 */
    if (error?.response?.status === 403 || error?.response?.status === 401) {
      history.push(loginPath);
    }
    return Promise.reject(error);
  },
);
