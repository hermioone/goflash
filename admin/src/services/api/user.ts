import { commonRequest } from './axios';
enum API {
  // 用户登录
  Login = '/api/auth/login',
  // 获取用户信息
  getUserInfo = '/api/account/profile/{item}',
}
export async function login({ username, password }) {
  const response = await commonRequest.post(
    API.Login,
    {
      credential: username,
      password,
    },
    {
      headers: {
        'Content-Type': 'application/json',
        authorization: undefined,
      },
    },
  );
  return response.data;
}

export async function getUserProfile(item: any) {
  const response = await commonRequest.get(`/api/account/profile/${item}`);
  return response.data;
}

export async function updateUserProfile({ age, avatar, gender, name, country }) {
  const response = await commonRequest.patch('/user/me', {
    age,
    avatar,
    gender,
    name,
    country,
  });
  return response.data;
}
