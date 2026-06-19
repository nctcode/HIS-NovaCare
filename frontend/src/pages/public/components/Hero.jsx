import React from 'react';
import { Button } from 'antd';
import { motion } from 'framer-motion';
import { CalendarOutlined, RobotOutlined } from '@ant-design/icons';
import './Hero.css';

const Hero = () => {
  return (
    <section className="hero-section">
      <div className="hero-background"></div>
      <div className="hero-content section-container">
        <motion.div 
          className="hero-text-wrapper"
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8 }}
        >
          <motion.div 
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ delay: 0.3, duration: 0.5 }}
            className="hero-badge"
          >
            Hệ sinh thái Y tế Thông minh
          </motion.div>
          <h1 className="hero-title">
            Chăm sóc sức khỏe toàn diện với <span className="highlight">Công nghệ số</span>
          </h1>
          <p className="hero-subtitle">
            Trải nghiệm dịch vụ y tế đẳng cấp, cá nhân hóa bằng Trí tuệ Nhân tạo. Nhanh chóng, chính xác và luôn đồng hành cùng bạn 24/7.
          </p>
          
          <div className="hero-actions">
            <Button type="primary" size="large" icon={<CalendarOutlined />} className="hero-btn primary-btn">
              Đặt lịch khám ngay
            </Button>
            <Button size="large" icon={<RobotOutlined />} className="hero-btn secondary-btn">
              Trò chuyện với AI Assistant
            </Button>
          </div>
        </motion.div>

        <motion.div 
          className="hero-image-wrapper"
          initial={{ opacity: 0, x: 50 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.8, delay: 0.2 }}
        >
          {/* Illustration or Image placeholder */}
          <div className="hero-image-placeholder glass-panel">
            <div className="floating-card card-1">
              <span className="dot pulse-green"></span> Trạng thái: Ổn định
            </div>
            <div className="floating-card card-2">
              <span className="dot pulse-blue"></span> AI phân tích: 100%
            </div>
          </div>
        </motion.div>
      </div>
    </section>
  );
};

export default Hero;
