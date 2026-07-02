import React, { useState } from 'react';
import { Bell, Search, User, LogOut } from 'lucide-react';
import { Dropdown, Tag, message } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import ProfileModal from '../ProfileModal';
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

  const getFormattedDate = () => {
    const days = ['Chủ nhật', 'Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7'];
    const now = new Date();
    const dayName = days[now.getDay()];
    
    // Vi-VN formats as D/M/YYYY
    const d = now.getDate().toString().padStart(2, '0');
    const m = (now.getMonth() + 1).toString().padStart(2, '0');
    const y = now.getFullYear();
    return `${dayName}, ${d}/${m}/${y}`;
  };

  const displayName = user?.fullName || user?.username || 'Thành viên';

  return (
    <>
      <header className="header glass-panel">
        <div className="header-welcome">
          <h2 className="welcome-title">Xin chào, {displayName}</h2>
          <span className="welcome-date">{getFormattedDate()}</span>
        </div>
        <div className="header-actions">
          <div className="header-search">
            <Search size={18} color="var(--text-secondary)" />
            <input type="text" placeholder="Tìm tên bác sĩ, triệu chứng bệnh,..." />
          </div>
          <button className="icon-btn">
            <Bell size={20} />
            <span className="badge">9+</span>
          </button>
          
          <Dropdown menu={{ items }} placement="bottomRight" arrow trigger={['click', 'hover']}>
            <div className="user-profile-card" style={{ cursor: 'pointer' }}>
              <div className="avatar">
                <User size={18} />
              </div>
              <span className="user-profile-name">{displayName}</span>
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
