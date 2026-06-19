import React from 'react';
import { Button } from 'antd';
import { Activity } from 'lucide-react';
import { Link } from 'react-router-dom';

const PublicHeader = () => {
  return (
    <header className="public-header">
      <div className="public-header-container">
        <Link to="/" className="public-logo">
          <Activity size={32} color="var(--primary-color)" />
          NovaCare
        </Link>
        
        <nav className="public-menu">
          <a href="#about" className="public-menu-item">Giới thiệu</a>
          <a href="#services" className="public-menu-item">Dịch vụ</a>
          <a href="#doctors" className="public-menu-item">Đội ngũ bác sĩ</a>
          <a href="#contact" className="public-menu-item">Liên hệ</a>
        </nav>
        
        <div className="public-header-actions">
          <Link to="/login">
            <Button type="primary" size="large" style={{ borderRadius: '8px', fontWeight: 600 }}>
              Đăng nhập / Đăng ký
            </Button>
          </Link>
        </div>
      </div>
    </header>
  );
};

export default PublicHeader;
