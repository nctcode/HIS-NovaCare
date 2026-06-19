import React from 'react';
import { Row, Col } from 'antd';
import { Activity, Mail, Phone, MapPin } from 'lucide-react';
import { FacebookOutlined, TwitterOutlined, LinkedinOutlined, InstagramOutlined } from '@ant-design/icons';
import './PublicFooter.css';

const PublicFooter = () => {
  return (
    <footer id="contact" className="public-footer">
      <div className="section-container">
        <Row gutter={[48, 48]}>
          <Col xs={24} md={8}>
            <div className="footer-logo">
              <Activity size={32} color="var(--primary-color)" />
              <h2>NovaCare</h2>
            </div>
            <p className="footer-desc">
              NovaCare là hệ thống bệnh viện thông minh tiên phong ứng dụng trí tuệ nhân tạo và công nghệ số vào quy trình chăm sóc sức khỏe toàn diện.
            </p>
            <div className="social-links">
              <a href="#" className="social-icon"><FacebookOutlined /></a>
              <a href="#" className="social-icon"><TwitterOutlined /></a>
              <a href="#" className="social-icon"><LinkedinOutlined /></a>
              <a href="#" className="social-icon"><InstagramOutlined /></a>
            </div>
          </Col>
          
          <Col xs={24} sm={12} md={5}>
            <h3 className="footer-title">Dịch Vụ</h3>
            <ul className="footer-links">
              <li><a href="#">Khám Chuyên Khoa</a></li>
              <li><a href="#">Khám Tổng Quát</a></li>
              <li><a href="#">Telemedicine</a></li>
              <li><a href="#">Dịch Vụ Tại Nhà</a></li>
              <li><a href="#">Bảo Hiểm Y Tế</a></li>
            </ul>
          </Col>
          
          <Col xs={24} sm={12} md={5}>
            <h3 className="footer-title">Liên Kết</h3>
            <ul className="footer-links">
              <li><a href="#about">Về Chúng Tôi</a></li>
              <li><a href="#doctors">Đội Ngũ Bác Sĩ</a></li>
              <li><a href="#">Tin Tức Y Tế</a></li>
              <li><a href="#">Tuyển Dụng</a></li>
              <li><a href="#">Câu Hỏi Thường Gặp</a></li>
            </ul>
          </Col>
          
          <Col xs={24} md={6}>
            <h3 className="footer-title">Liên Hệ</h3>
            <ul className="contact-info">
              <li>
                <MapPin size={18} />
                <span>123 Đường Y Tế, Phường Công Nghệ, Quận 1, TP. HCM</span>
              </li>
              <li>
                <Phone size={18} />
                <span>1900 1234 (Hotline 24/7)</span>
              </li>
              <li>
                <Mail size={18} />
                <span>contact@novacare.vn</span>
              </li>
            </ul>
          </Col>
        </Row>
        
        <div className="footer-bottom">
          <p>&copy; {new Date().getFullYear()} NovaCare Hospital System. All rights reserved.</p>
          <div className="footer-policy-links">
            <a href="#">Chính Sách Bảo Mật</a>
            <a href="#">Điều Khoản Sử Dụng</a>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default PublicFooter;
