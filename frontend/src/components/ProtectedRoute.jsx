/**
 * @file ProtectedRoute.jsx
 * @description Guard component bảo vệ routes theo authentication và role.
 *   - Chưa đăng nhập → redirect /login
 *   - Không đủ role  → hiển thị trang 403
 *   - Loading        → hiển thị spinner toàn màn hình
 */
import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { Spin, Result, Button } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const FullScreenLoader = () => (
  <div style={{
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    height: '100vh',
    flexDirection: 'column',
    gap: 16,
    background: 'var(--background-color)',
  }}>
    <Spin size="large" />
    <span style={{ color: 'var(--text-secondary)', fontSize: '0.9rem' }}>
      Đang xác thực phiên làm việc…
    </span>
  </div>
);

const ForbiddenPage = () => {
  const navigate = useNavigate();
  return (
    <div style={{
      display: 'flex',
      justifyContent: 'center',
      alignItems: 'center',
      minHeight: '100vh',
      background: 'var(--background-color)',
    }}>
      <Result
        status="403"
        title="403 – Không có quyền truy cập"
        subTitle="Xin lỗi, tài khoản của bạn không có quyền truy cập trang này."
        extra={[
          <Button type="primary" key="home" onClick={() => navigate('/')}>
            Về trang chủ
          </Button>,
          <Button key="back" onClick={() => navigate(-1)}>
            Quay lại
          </Button>,
        ]}
      />
    </div>
  );
};

/**
 * @param {Object} props
 * @param {React.ReactNode} props.children       - Nội dung được bảo vệ
 * @param {string[]}        [props.allowedRoles] - Danh sách role được phép; undefined = mọi user đã đăng nhập
 */
const ProtectedRoute = ({ children, allowedRoles }) => {
  const { isAuthenticated, loading, user } = useAuth();
  const location = useLocation();

  // Đang khởi tạo session → hiển thị spinner
  if (loading) return <FullScreenLoader />;

  // Chưa đăng nhập → redirect về login, lưu lại URL để quay lại sau
  if (!isAuthenticated) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  // Kiểm tra role (nếu route yêu cầu role cụ thể)
  if (allowedRoles?.length && user?.roles) {
    const hasAccess = user.roles.some((r) => allowedRoles.includes(r));
    if (!hasAccess) return <ForbiddenPage />;
  }

  return children;
};

export default ProtectedRoute;
