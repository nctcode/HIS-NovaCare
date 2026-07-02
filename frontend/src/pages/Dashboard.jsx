import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getDashboardPath } from '../utils/roles';

/**
 * Dashboard dispatcher
 * Điều hướng người dùng tới trang Dashboard tương ứng với vai trò của họ
 */
const Dashboard = () => {
  const { user } = useAuth();
  
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  
  return <Navigate to={getDashboardPath(user)} replace />;
};

export default Dashboard;
