/**
 * @file AuthContext.jsx
 * @description Auth Provider quản lý toàn bộ trạng thái xác thực của ứng dụng.
 *   - Lưu / đọc token từ localStorage qua tokenUtils
 *   - Tự động khôi phục session khi reload trang
 *   - Cung cấp login, logout, register, hasRole, hasAnyRole
 */
import React, {
  createContext,
  useState,
  useContext,
  useEffect,
  useCallback,
} from 'react';
import authApi from '../services/authApi';
import { getToken, setToken, removeToken, isTokenExpired } from '../utils/tokenUtils';
import { hasRole as checkRole, hasAnyRole as checkAnyRole } from '../utils/roles';

// ──────────────────────────────────────────────────────────────
const AuthContext = createContext(null);

// ──────────────────────────────────────────────────────────────
export const AuthProvider = ({ children }) => {
  const [user, setUser]       = useState(null);
  const [loading, setLoading] = useState(true);

  // ────────────────────────────────────────────────────────────
  // Khôi phục session khi app khởi động
  // ────────────────────────────────────────────────────────────
  const loadUser = useCallback(async () => {
    const token = getToken();

    if (!token || isTokenExpired(token)) {
      // Token không tồn tại hoặc đã hết hạn → clear & skip
      removeToken();
      localStorage.removeItem('user');
      setLoading(false);
      return;
    }

    try {
      const profile = await authApi.getMe();
      setUser(profile);
      localStorage.setItem('user', JSON.stringify(profile));
    } catch (err) {
      console.warn('[AuthContext] Không thể lấy profile:', err?.message);
      removeToken();
      localStorage.removeItem('user');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadUser();
  }, [loadUser]);

  // ────────────────────────────────────────────────────────────
  // Đăng nhập
  // ────────────────────────────────────────────────────────────
  const login = async (loginId, password) => {
    try {
      const response = await authApi.login({ loginId, password });

      // Backend trả về accessToken (hoặc token)
      const token = response?.accessToken || response?.token;
      if (!token) throw new Error('Server không trả về token');

      setToken(token);

      // Lấy profile đầy đủ
      const profile = await authApi.getMe();
      localStorage.setItem('user', JSON.stringify(profile));
      setUser(profile);

      return { success: true, user: profile };
    } catch (error) {
      const message =
        error?.response?.data?.message ||
        error?.message ||
        'Đăng nhập thất bại. Kiểm tra lại thông tin đăng nhập.';
      return { success: false, message };
    }
  };

  // ────────────────────────────────────────────────────────────
  // Đăng xuất
  // ────────────────────────────────────────────────────────────
  const logout = useCallback(async () => {
    try {
      await authApi.logout();
    } catch (_) {
      // Bỏ qua lỗi backend logout
    } finally {
      removeToken();
      localStorage.removeItem('user');
      setUser(null);
    }
  }, []);

  // ────────────────────────────────────────────────────────────
  // Đăng ký
  // ────────────────────────────────────────────────────────────
  const register = async (usernameOrData, email, password) => {
    try {
      const payload = typeof usernameOrData === 'object'
        ? usernameOrData
        : { username: usernameOrData, email, password };
      await authApi.register(payload);
      return { success: true };
    } catch (error) {
      const message =
        error?.response?.data?.message ||
        'Đăng ký thất bại. Tên đăng nhập hoặc email có thể đã tồn tại.';
      return { success: false, message };
    }
  };

  // ────────────────────────────────────────────────────────────
  // Helpers kiểm tra quyền
  // ────────────────────────────────────────────────────────────
  const hasRole    = (role)   => checkRole(user, role);
  const hasAnyRole = (roles)  => checkAnyRole(user, roles);

  // ────────────────────────────────────────────────────────────
  const value = {
    user,
    loading,
    isAuthenticated: !!user,
    login,
    logout,
    register,
    loadUser,
    hasRole,
    hasAnyRole,
  };

  return (
    <AuthContext.Provider value={value}>
      {/* Hiển thị children ngay; loading được xử lý ở ProtectedRoute */}
      {children}
    </AuthContext.Provider>
  );
};

// ──────────────────────────────────────────────────────────────
// Hook để sử dụng AuthContext (backward-compat export)
// ──────────────────────────────────────────────────────────────
export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth phải được dùng bên trong <AuthProvider>');
  return ctx;
};

export default AuthContext;
