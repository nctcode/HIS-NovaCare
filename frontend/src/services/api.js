/**
 * @file api.js
 * @description Axios instance trung tâm với interceptors xử lý auth và lỗi
 */
import axios from 'axios';
import { getToken, removeToken } from '../utils/tokenUtils';

const api = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
  timeout: 15000,
});

// ============================================================
// REQUEST INTERCEPTOR: Gắn token vào mỗi request
// ============================================================
api.interceptors.request.use(
  (config) => {
    const token = getToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// ============================================================
// RESPONSE INTERCEPTOR: Xử lý response & lỗi 401/403
// ============================================================
api.interceptors.response.use(
  // Thành công: trả về data trực tiếp (bỏ wrapper axios)
  (response) => {
    if (response && response.data !== undefined) {
      return response.data;
    }
    return response;
  },
  (error) => {
    const status = error.response?.status;

    if (status === 401) {
      // Token hết hạn hoặc không hợp lệ → tự động đăng xuất
      console.warn('[api] 401 Unauthorized – xóa token và chuyển về login');
      removeToken();
      localStorage.removeItem('user');
      // Dùng window.location để tránh vòng lặp circular dependency với AuthContext
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login?session=expired';
      }
    } else if (status === 403) {
      console.warn('[api] 403 Forbidden – không có quyền truy cập');
    } else if (status >= 500) {
      console.error('[api] Server error:', error.response?.data);
    }

    return Promise.reject(error);
  }
);

export default api;
