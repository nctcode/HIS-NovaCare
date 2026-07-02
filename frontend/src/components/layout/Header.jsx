import React, { useState, useEffect } from 'react';
import { Bell, Search, User, LogOut, ArrowRight } from 'lucide-react';
import { Dropdown, Tag, message, Divider, List } from 'antd';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { notificationApi } from '../../api/notificationApi';
import ProfileModal from '../ProfileModal';
import dayjs from 'dayjs';
import './Header.css';

const Header = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [isProfileVisible, setIsProfileVisible] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const [recentNotifications, setRecentNotifications] = useState([]);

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

  const fetchUnreadAndRecent = async () => {
    try {
      const count = await notificationApi.getUnreadCount();
      setUnreadCount(count);

      const res = await notificationApi.getNotifications({ page: 0, size: 5 });
      setRecentNotifications(res.content || []);
    } catch (err) {
      console.warn('Failed to load notifications in header');
    }
  };

  useEffect(() => {
    if (user) {
      fetchUnreadAndRecent();
      const interval = setInterval(fetchUnreadAndRecent, 30000);
      return () => clearInterval(interval);
    }
  }, [user]);

  const handleNotificationClick = async (notif) => {
    if (notif.channel === 'IN_APP' && !notif.readAt) {
      try {
        await notificationApi.markAsRead(notif.id);
        fetchUnreadAndRecent();
      } catch (err) {
        console.error(err);
      }
    }
    navigate('/notifications');
  };

  const handleMarkAllRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      message.success('Đã đọc tất cả thông báo');
      fetchUnreadAndRecent();
    } catch (err) {
      message.error('Thao tác thất bại');
    }
  };

  const notificationMenu = (
    <div className="glass-panel header-notifications-dropdown" style={{ width: 320, padding: 12, backgroundColor: '#fff', boxShadow: '0 4px 12px rgba(0,0,0,0.15)', borderRadius: 8 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8 }}>
        <span style={{ fontWeight: 'bold' }}>Thông báo mới nhất</span>
        {unreadCount > 0 && (
          <a onClick={handleMarkAllRead} style={{ fontSize: '0.8rem', cursor: 'pointer' }}>Đọc tất cả</a>
        )}
      </div>
      <Divider style={{ margin: '8px 0' }} />
      {recentNotifications.length > 0 ? (
        <List
          size="small"
          dataSource={recentNotifications}
          renderItem={item => (
            <List.Item 
              onClick={() => handleNotificationClick(item)}
              style={{ 
                cursor: 'pointer', 
                padding: '8px 4px', 
                background: item.channel === 'IN_APP' && !item.readAt ? '#f0f5ff' : 'transparent',
                borderRadius: 4
              }}
            >
              <div style={{ fontSize: '0.85rem', width: '100%' }}>
                <div style={{ fontWeight: item.channel === 'IN_APP' && !item.readAt ? 'bold' : 'normal', color: '#333' }}>
                  {item.subject || 'Thông báo hệ thống'}
                </div>
                <div style={{ color: '#666', fontSize: '0.75rem', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                  {item.content.replace(/<[^>]*>?/gm, '')}
                </div>
                <small style={{ color: '#999', fontSize: '0.7rem' }}>
                  {dayjs(item.createdAt).format('DD/MM HH:mm')}
                </small>
              </div>
            </List.Item>
          )}
        />
      ) : (
        <div style={{ textAlign: 'center', padding: '16px 0', color: '#999' }}>Không có thông báo mới</div>
      )}
      <Divider style={{ margin: '8px 0' }} />
      <div style={{ textAlign: 'center' }}>
        <a onClick={() => navigate('/notifications')} style={{ fontSize: '0.85rem', fontWeight: 'bold', cursor: 'pointer' }}>
          Xem tất cả thông báo <ArrowRight size={14} style={{ verticalAlign: 'middle', marginLeft: 4, display: 'inline' }} />
        </a>
      </div>
    </div>
  );

  const getFormattedDate = () => {
    const days = ['Chủ nhật', 'Thứ 2', 'Thứ 3', 'Thứ 4', 'Thứ 5', 'Thứ 6', 'Thứ 7'];
    const now = new Date();
    const dayName = days[now.getDay()];
    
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
          
          <Dropdown dropdownRender={() => notificationMenu} placement="bottomRight" arrow trigger={['click']}>
            <button className="icon-btn" style={{ position: 'relative' }}>
              <Bell size={20} />
              {unreadCount > 0 && (
                <span className="badge">{unreadCount > 9 ? '9+' : unreadCount}</span>
              )}
            </button>
          </Dropdown>
          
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
