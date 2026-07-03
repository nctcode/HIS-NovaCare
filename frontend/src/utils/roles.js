/**
 * @file roles.js
 * @description Định nghĩa các hằng số role và hàm kiểm tra quyền cho NovaCare HIS
 */

// ============================================================
// Các role trong hệ thống
// ============================================================
export const ROLES = {
  ADMIN:          'ADMIN',
  DOCTOR:         'DOCTOR',
  NURSE:          'NURSE',
  RECEPTIONIST:   'RECEPTIONIST',
  PHARMACIST:     'PHARMACIST',
  ACCOUNTANT:     'ACCOUNTANT',
  LAB_TECH:       'LAB_TECH',
  RADIOLOGY_TECH: 'RADIOLOGY_TECH',
  RADIOLOGIST:    'RADIOLOGIST',
  PATIENT:        'PATIENT',
};

// ============================================================
// Màu sắc badge theo role (Ant Design Tag colors)
// ============================================================
export const ROLE_COLORS = {
  [ROLES.ADMIN]:        'red',
  [ROLES.DOCTOR]:       'blue',
  [ROLES.NURSE]:        'cyan',
  [ROLES.RECEPTIONIST]: 'geekblue',
  [ROLES.PHARMACIST]:   'purple',
  [ROLES.ACCOUNTANT]:   'orange',
  [ROLES.LAB_TECH]:     'lime',
  [ROLES.RADIOLOGY_TECH]: 'purple',
  [ROLES.RADIOLOGIST]:  'gold',
  [ROLES.PATIENT]:      'green',
};

// ============================================================
// Tên hiển thị tiếng Việt cho từng role
// ============================================================
export const ROLE_LABELS = {
  [ROLES.ADMIN]:        'Quản trị viên',
  [ROLES.DOCTOR]:       'Bác sĩ',
  [ROLES.NURSE]:        'Điều dưỡng',
  [ROLES.RECEPTIONIST]: 'Lễ tân',
  [ROLES.PHARMACIST]:   'Dược sĩ',
  [ROLES.ACCOUNTANT]:   'Kế toán',
  [ROLES.LAB_TECH]:     'Kỹ thuật viên XN',
  [ROLES.RADIOLOGY_TECH]: 'Kỹ thuật viên CĐHA',
  [ROLES.RADIOLOGIST]:  'Bác sĩ CĐHA',
  [ROLES.PATIENT]:      'Bệnh nhân',
};

// ============================================================
// URL dashboard mặc định cho từng role (redirect sau login)
// ============================================================
export const ROLE_DASHBOARD_PATHS = {
  [ROLES.ADMIN]:        '/admin/dashboard',
  [ROLES.DOCTOR]:       '/doctor/dashboard',
  [ROLES.NURSE]:        '/nurse/dashboard',
  [ROLES.RECEPTIONIST]: '/receptionist/dashboard',
  [ROLES.PHARMACIST]:   '/pharmacist/dashboard',
  [ROLES.ACCOUNTANT]:   '/accountant/dashboard',
  [ROLES.LAB_TECH]:     '/lab-tech/dashboard',
  [ROLES.RADIOLOGY_TECH]: '/radiology/dashboard',
  [ROLES.RADIOLOGIST]:  '/radiology/read',
  [ROLES.PATIENT]:      '/patient/dashboard',
};

// ============================================================
// Hàm tiện ích kiểm tra quyền
// ============================================================

/**
 * Kiểm tra user có một role cụ thể không
 * @param {Object} user - user object từ AuthContext
 * @param {string} role - role cần kiểm tra
 * @returns {boolean}
 */
export const hasRole = (user, role) => {
  if (!user?.roles) return false;
  return user.roles.includes(role);
};

/**
 * Kiểm tra user có ít nhất một trong các role được chỉ định
 * @param {Object} user - user object từ AuthContext
 * @param {string[]} roles - mảng role cần kiểm tra
 * @returns {boolean}
 */
export const hasAnyRole = (user, roles) => {
  if (!user?.roles || !roles?.length) return false;
  return roles.some(role => user.roles.includes(role));
};

/**
 * Kiểm tra user có tất cả các role được chỉ định không
 * @param {Object} user - user object từ AuthContext
 * @param {string[]} roles - mảng role cần kiểm tra
 * @returns {boolean}
 */
export const hasAllRoles = (user, roles) => {
  if (!user?.roles || !roles?.length) return false;
  return roles.every(role => user.roles.includes(role));
};

/**
 * Lấy role chính (đầu tiên) của user
 * @param {Object} user
 * @returns {string|null}
 */
export const getPrimaryRole = (user) => {
  if (!user?.roles?.length) return null;
  // Ưu tiên role cao nhất
  const priority = [ROLES.ADMIN, ROLES.DOCTOR, ROLES.NURSE, ROLES.PHARMACIST, ROLES.ACCOUNTANT, ROLES.LAB_TECH, ROLES.RADIOLOGY_TECH, ROLES.RADIOLOGIST, ROLES.RECEPTIONIST, ROLES.PATIENT];
  return priority.find(r => user.roles.includes(r)) || user.roles[0];
};

/**
 * Lấy URL dashboard phù hợp theo role
 * @param {Object} user
 * @returns {string}
 */
export const getDashboardPath = (user) => {
  const primary = getPrimaryRole(user);
  return ROLE_DASHBOARD_PATHS[primary] || '/admin';
};
