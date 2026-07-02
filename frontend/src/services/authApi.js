/**
 * @file authApi.js
 * @description Các API calls liên quan đến xác thực - login, logout, register, getMe
 */
import api from './api';

const authApi = {
  login: (data) =>
    api.post('/auth/login', {
      loginId: data.loginId || data.username,
      password: data.password,
    }),

  /**
   * Đăng ký tài khoản bệnh nhân
   * @param {{ username, email, password, roles }} data
   */
  register: (data) =>
    api.post('/auth/register', {
      roles: ['PATIENT'],
      ...data,
    }),

  /**
   * Lấy thông tin user hiện tại theo token
   */
  getMe: () => api.get('/auth/me'),

  /**
   * Đăng xuất (gọi BE để invalidate token nếu có)
   */
  logout: () =>
    api.post('/auth/logout').catch(() => {
      // Bỏ qua lỗi logout phía BE; vẫn xóa token ở FE
    }),
};

export default authApi;
