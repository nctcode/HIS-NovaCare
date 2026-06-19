import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, Users, Calendar, Settings, Activity } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import './Sidebar.css';

const Sidebar = () => {
  const { user } = useAuth();
  
  const allMenuItems = [
    { name: 'Tổng quan', icon: <LayoutDashboard size={20} />, path: '/admin', roles: ['ADMIN', 'DOCTOR', 'PATIENT'] },
    { name: 'Bệnh nhân', icon: <Users size={20} />, path: '/admin/patients', roles: ['ADMIN', 'DOCTOR'] },
    { name: 'Lịch hẹn', icon: <Calendar size={20} />, path: '/admin/appointments', roles: ['ADMIN', 'DOCTOR', 'PATIENT'] },
    { name: 'Cài đặt', icon: <Settings size={20} />, path: '/admin/settings', roles: ['ADMIN'] },
  ];

  // Lọc menu theo role của user hiện tại
  const userRoles = user?.roles || [];
  const menuItems = allMenuItems.filter(item => 
    item.roles.some(role => userRoles.includes(role))
  );

  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <Activity size={28} color="var(--primary-color)" />
        <h2>NovaCare</h2>
      </div>
      <nav className="sidebar-nav">
        {menuItems.map((item) => (
          <NavLink 
            to={item.path} 
            key={item.name}
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
            end={item.path === '/admin'}
          >
            {item.icon}
            <span>{item.name}</span>
          </NavLink>
        ))}
      </nav>
    </aside>
  );
};

export default Sidebar;
