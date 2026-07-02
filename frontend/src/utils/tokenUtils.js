/**
 * @file tokenUtils.js
 * @description Tiện ích quản lý JWT token an toàn trong localStorage
 */

const TOKEN_KEY = 'novacare_token';

// ============================================================
// CRUD token trong storage
// ============================================================

/** Lấy token từ localStorage */
export const getToken = () => localStorage.getItem(TOKEN_KEY);

/** Lưu token vào localStorage */
export const setToken = (token) => localStorage.setItem(TOKEN_KEY, token);

/** Xóa token khỏi localStorage */
export const removeToken = () => localStorage.removeItem(TOKEN_KEY);

// ============================================================
// Phân tích JWT payload
// ============================================================

/**
 * Giải mã JWT payload (không verify signature - chỉ để đọc claims)
 * @param {string} token
 * @returns {Object|null} payload object hoặc null nếu lỗi
 */
export const decodeToken = (token) => {
  if (!token) return null;
  try {
    const base64Payload = token.split('.')[1];
    if (!base64Payload) return null;
    // Xử lý base64url padding
    const padded = base64Payload.replace(/-/g, '+').replace(/_/g, '/');
    const decoded = atob(padded);
    return JSON.parse(decoded);
  } catch (e) {
    console.warn('[tokenUtils] Không thể giải mã token:', e.message);
    return null;
  }
};

/**
 * Kiểm tra token có hết hạn chưa
 * @param {string} token - JWT token
 * @param {number} bufferSeconds - khoảng dự phòng (giây) trước khi hết hạn (default 30s)
 * @returns {boolean} true nếu token đã hết hạn hoặc sắp hết hạn
 */
export const isTokenExpired = (token, bufferSeconds = 30) => {
  const payload = decodeToken(token);
  if (!payload?.exp) return true; // Không có exp => xem như hết hạn

  const nowInSeconds = Math.floor(Date.now() / 1000);
  return payload.exp < nowInSeconds + bufferSeconds;
};

/**
 * Lấy thời điểm token hết hạn dưới dạng Date
 * @param {string} token
 * @returns {Date|null}
 */
export const getTokenExpiry = (token) => {
  const payload = decodeToken(token);
  if (!payload?.exp) return null;
  return new Date(payload.exp * 1000);
};

/**
 * Kiểm tra token hiện tại trong storage có còn hợp lệ không
 * @returns {boolean}
 */
export const isCurrentTokenValid = () => {
  const token = getToken();
  if (!token) return false;
  return !isTokenExpired(token);
};
