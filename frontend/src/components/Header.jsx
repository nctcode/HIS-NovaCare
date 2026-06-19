import React, { useState } from 'react';
import { Bell, Search, User, LogOut } from 'lucide-react';
import { Dropdown, Tag, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import ProfileModal from './ProfileModal';
import './Header.css';

const Header = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [isProfileVisible, setIsProfileVisible] = useState(false);

  const handleLogout = () => {
    logout();
    message.success('Đăng xuất thành công!');
    navigate('/login');
  };

  const userRole = user?.roles?.[0] || 'PATIENT';
  const getRoleColor = (role) => {
    switch(role) {
      case 'ADMIN': return 'red';
      case 'DOCTOR': return 'blue';
      case 'PATIENT': return 'green';
      default: return 'default';
    }
  };

  const items = [
    {
      key: 'profile',
      label: 'Hồ sơ cá nhân',
      icon: <User size={16} />,
      onClick: () => setIsProfileVisible(true),
    },
    {
      type: 'divider',
    },
    {
      key: 'logout',
      label: <span style={{ color: 'red' }}>Đăng xuất</span>,
      icon: <LogOut size={16} color="red" />,
      onClick: handleLogout,
    },
  ];

  return (
    <>
      <header className="header glass-panel">
        <div className="header-search">
          <Search size={18} color="var(--text-secondary)" />
          <input type="text" placeholder="Tìm kiếm bệnh nhân, bác sĩ..." />
        </div>
        <div className="header-actions">
          <button className="icon-btn">
            <Bell size={20} />
            <span className="badge">3</span>
          </button>
          
          <Dropdown menu={{ items }} placement="bottomRight" arrow trigger={['click', 'hover']}>
            <div className="user-profile" style={{ cursor: 'pointer' }}>
              <div className="avatar">
                <User size={20} />
              </div>
              <div className="user-info">
                <span className="user-name">{user?.username || 'Khách'}</span>
                <span className="user-role">
                  <Tag color={getRoleColor(userRole)} style={{ margin: 0, marginTop: 2, fontSize: 10, lineHeight: '14px' }}>
                    {userRole}
                  </Tag>
                </span>
              </div>
            </div>
          </Dropdown>
        </div>
      </header>

      <ProfileModal 
        visible={isProfileVisible} 
        onClose={() => setIsProfileVisible(false)} 
        user={user} 
      />
    </>
  );
};

export default Header;
