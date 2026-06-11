import axios from 'axios';
import { ElMessage } from 'element-plus';

const http = axios.create({
  baseURL: '/api',
  withCredentials: true
});

http.interceptors.response.use(
  (response) => {
    const { data } = response;
    if (data && typeof data.code !== 'undefined') {
      if (data.code === 0) {
        return data.data;
      }
      ElMessage.error(data.message || '请求失败');
      return Promise.reject(new Error(data.message || '请求失败'));
    }
    return data;
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '请求异常';
    ElMessage.error(message);
    return Promise.reject(error);
  }
);

export default http;
