import React, { createContext, useState, useContext, useEffect } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext();

export const useAuth = () => useContext(AuthContext);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Khởi tạo state từ localStorage khi ứng dụng mới load
  useEffect(() => {
    const fetchProfile = async () => {
      const token = localStorage.getItem('token');
      if (token) {
        try {
          // Lấy thông tin user thực tế từ Backend
          const response = await axiosClient.get('/auth/me');
          setUser(response);
          localStorage.setItem('user', JSON.stringify(response));
        } catch (error) {
          console.error('Failed to fetch profile:', error);
          // Nếu token hết hạn hoặc lỗi, clear local storage
          localStorage.removeItem('token');
          localStorage.removeItem('user');
        }
      }
      setLoading(false);
    };
    
    fetchProfile();
  }, []);

  const login = async (username, password) => {
    try {
      const response = await axiosClient.post('/auth/login', { username, password });
      
      const { token } = response;
      localStorage.setItem('token', token);
      
      // Gọi API /auth/me để lấy user thật
      const profile = await axiosClient.get('/auth/me');
      localStorage.setItem('user', JSON.stringify(profile));
      setUser(profile);
      
      return { success: true };
    } catch (error) {
      console.error('Login error:', error);
      return { 
        success: false, 
        message: error.response?.data?.message || 'Đăng nhập thất bại. Vui lòng kiểm tra lại tài khoản và mật khẩu.' 
      };
    }
  };

  const register = async (username, email, password) => {
    try {
      await axiosClient.post('/auth/register', { 
        username, 
        email, 
        password,
        roles: ["PATIENT"] // Mặc định role
      });
      return { success: true };
    } catch (error) {
      console.error('Register error:', error);
      return { 
        success: false, 
        message: error.response?.data?.message || 'Đăng ký thất bại. Tên đăng nhập hoặc email có thể đã tồn tại.' 
      };
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  };

  const value = {
    user,
    loading,
    login,
    register,
    logout,
    isAuthenticated: !!user
  };

  return (
    <AuthContext.Provider value={value}>
      {!loading && children}
    </AuthContext.Provider>
  );
};
