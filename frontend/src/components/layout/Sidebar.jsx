import React from 'react';
import { NavLink } from 'react-router-dom';
import { 
  LayoutDashboard, Users, Calendar, Settings, Activity, 
  Building2, DoorOpen, Stethoscope, FileSpreadsheet, HeartPulse,
  Pill, Package, CreditCard, DollarSign, Bell, FlaskConical, Image
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { ROLES, getDashboardPath } from '../../utils/roles';
import './Sidebar.css';

const Sidebar = () => {
  const { user } = useAuth();
  
  const allMenuItems = [
    { 
      name: 'Tổng quan', 
      icon: <LayoutDashboard size={20} />, 
      path: getDashboardPath(user), 
      roles: [ROLES.ADMIN, ROLES.DOCTOR, ROLES.PATIENT, ROLES.NURSE, ROLES.RECEPTIONIST, ROLES.PHARMACIST, ROLES.ACCOUNTANT, ROLES.LAB_TECH, ROLES.RADIOLOGY_TECH, ROLES.RADIOLOGIST] 
    },
    { 
      name: 'Bệnh nhân', 
      icon: <Users size={20} />, 
      path: '/admin/patients', 
      roles: [ROLES.ADMIN, ROLES.DOCTOR, ROLES.NURSE, ROLES.RECEPTIONIST] 
    },
    { 
      name: 'Lịch hẹn', 
      icon: <Calendar size={20} />, 
      path: '/patient/appointments', 
      roles: [ROLES.PATIENT] 
    },
    { 
      name: 'Lịch hẹn', 
      icon: <Calendar size={20} />, 
      path: '/doctor/appointments', 
      roles: [ROLES.DOCTOR] 
    },
    { 
      name: 'Lịch hẹn', 
      icon: <Calendar size={20} />, 
      path: '/receptionist/appointments', 
      roles: [ROLES.RECEPTIONIST] 
    },
    { 
      name: 'Lịch hẹn', 
      icon: <Calendar size={20} />, 
      path: '/admin/appointments', 
      roles: [ROLES.ADMIN, ROLES.NURSE] 
    },
    { 
      name: 'Quản lý hàng đợi', 
      icon: <Users size={20} />, 
      path: '/receptionist/queue', 
      roles: [ROLES.RECEPTIONIST, ROLES.ADMIN] 
    },
    { 
      name: 'Hàng đợi của tôi', 
      icon: <Users size={20} />, 
      path: '/doctor/queue', 
      roles: [ROLES.DOCTOR, ROLES.NURSE, ROLES.ADMIN] 
    },
    { 
      name: 'Bệnh nhân của tôi', 
      icon: <Users size={20} />, 
      path: '/doctor/patients', 
      roles: [ROLES.DOCTOR, ROLES.ADMIN] 
    },
    { 
      name: 'Khám bệnh', 
      icon: <Stethoscope size={20} />, 
      path: '/doctor/examination', 
      roles: [ROLES.DOCTOR, ROLES.ADMIN] 
    },
    { 
      name: 'Đơn thuốc', 
      icon: <FileSpreadsheet size={20} />, 
      path: '/doctor/prescriptions', 
      roles: [ROLES.DOCTOR, ROLES.ADMIN] 
    },
    { 
      name: 'Đơn thuốc của tôi', 
      icon: <FileSpreadsheet size={20} />, 
      path: '/patient/prescriptions', 
      roles: [ROLES.PATIENT] 
    },
    { 
      name: 'Cấp phát thuốc', 
      icon: <Pill size={20} />, 
      path: '/pharmacist/dashboard', 
      roles: [ROLES.PHARMACIST, ROLES.ADMIN] 
    },
    { 
      name: 'Quản lý tồn kho', 
      icon: <Package size={20} />, 
      path: '/pharmacist/inventory', 
      roles: [ROLES.PHARMACIST, ROLES.ADMIN] 
    },
    { 
      name: 'Thu viện phí', 
      icon: <DollarSign size={20} />, 
      path: '/accountant/dashboard', 
      roles: [ROLES.ACCOUNTANT, ROLES.ADMIN] 
    },
    { 
      name: 'Quản lý tạm ứng', 
      icon: <CreditCard size={20} />, 
      path: '/accountant/deposits', 
      roles: [ROLES.ACCOUNTANT, ROLES.ADMIN] 
    },
    { 
      name: 'Hóa đơn của tôi', 
      icon: <FileSpreadsheet size={20} />, 
      path: '/patient/billing', 
      roles: [ROLES.PATIENT] 
    },
    { 
      name: 'Xét nghiệm (LIS)', 
      icon: <FlaskConical size={20} />, 
      path: '/lab/dashboard', 
      roles: [ROLES.LAB_TECH, ROLES.ADMIN] 
    },
    { 
      name: 'Kết quả xét nghiệm', 
      icon: <FlaskConical size={20} />, 
      path: '/patient/lab-results', 
      roles: [ROLES.PATIENT] 
    },
    { 
      name: 'Hình ảnh (RIS)', 
      icon: <Image size={20} />, 
      path: '/radiology/dashboard', 
      roles: [ROLES.RADIOLOGY_TECH, ROLES.ADMIN] 
    },
    { 
      name: 'Đọc kết quả CĐHA', 
      icon: <Image size={20} />, 
      path: '/radiology/read', 
      roles: [ROLES.RADIOLOGIST, ROLES.ADMIN] 
    },
    { 
      name: 'Kết quả CĐHA', 
      icon: <Image size={20} />, 
      path: '/patient/ris-results', 
      roles: [ROLES.PATIENT] 
    },
    { 
      name: 'Thông báo', 
      icon: <Bell size={20} />, 
      path: '/notifications', 
      roles: Object.values(ROLES) 
    },
    
    // Doctor/Nurse schedule
    { 
      name: 'Lịch trực của tôi', 
      icon: <Calendar size={20} />, 
      path: '/doctor/schedule', 
      roles: [ROLES.DOCTOR, ROLES.NURSE] 
    },
    
    // Master data (only for ADMIN)
    { name: 'Khoa / Phòng ban', icon: <Building2 size={20} />, path: '/admin/master/departments', roles: [ROLES.ADMIN], section: 'danh-muc' },
    { name: 'Phòng bệnh', icon: <DoorOpen size={20} />, path: '/admin/master/rooms', roles: [ROLES.ADMIN], section: 'danh-muc' },
    { name: 'Chuyên khoa', icon: <Stethoscope size={20} />, path: '/admin/master/specialties', roles: [ROLES.ADMIN], section: 'danh-muc' },
    { name: 'Danh mục ICD-10', icon: <FileSpreadsheet size={20} />, path: '/admin/master/icd10', roles: [ROLES.ADMIN], section: 'danh-muc' },
    { name: 'Danh mục dịch vụ', icon: <HeartPulse size={20} />, path: '/admin/master/services', roles: [ROLES.ADMIN], section: 'danh-muc' },

    // Admin schedule & leaves
    { name: 'Quản lý lịch trực', icon: <Calendar size={20} />, path: '/admin/schedule', roles: [ROLES.ADMIN], section: 'quan-ly-lich' },
    { name: 'Lịch báo nghỉ', icon: <FileSpreadsheet size={20} />, path: '/admin/leaves', roles: [ROLES.ADMIN], section: 'quan-ly-lich' },

    { name: 'Quản trị hệ thống', icon: <Settings size={20} />, path: '/admin/settings', roles: [ROLES.ADMIN] },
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
        <h2>Care Clinic</h2>
      </div>
      <nav className="sidebar-nav">
        {menuItems.map((item, index) => {
          const showHeader = (item.section === 'danh-muc' && (index === 0 || menuItems[index - 1].section !== 'danh-muc')) ||
                             (item.section === 'quan-ly-lich' && (index === 0 || menuItems[index - 1].section !== 'quan-ly-lich'));
          const sectionTitle = item.section === 'danh-muc' ? 'Danh mục dùng chung' : 'Điều phối & Lịch trực';
          return (
            <React.Fragment key={item.name}>
              {showHeader && <div className="sidebar-section-header">{sectionTitle}</div>}
              <NavLink 
                to={item.path} 
                className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
                end={item.path === getDashboardPath(user)}
              >
                {item.icon}
                <span>{item.name}</span>
              </NavLink>
            </React.Fragment>
          );
        })}
      </nav>
    </aside>
  );
};

export default Sidebar;
