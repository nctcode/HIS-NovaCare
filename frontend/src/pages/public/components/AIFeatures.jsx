import React from 'react';
import { Row, Col, Button } from 'antd';
import { motion } from 'framer-motion';
import { RocketOutlined, SafetyCertificateOutlined, ThunderboltOutlined } from '@ant-design/icons';
import './AIFeatures.css';

const AIFeatures = () => {
  return (
    <section className="ai-features-section">
      <div className="ai-bg-elements">
        <div className="ai-grid-pattern"></div>
        <div className="ai-glow-1"></div>
        <div className="ai-glow-2"></div>
      </div>
      
      <div className="section-container relative-z">
        <Row gutter={[48, 48]} align="middle">
          <Col xs={24} md={12}>
            <motion.div
              initial={{ opacity: 0, x: -50 }}
              whileInView={{ opacity: 1, x: 0 }}
              viewport={{ once: true }}
              transition={{ duration: 0.8 }}
            >
              <div className="tech-badge">NovaCare AI Engine</div>
              <h2 className="ai-title">Chẩn đoán Sớm - Độ chính xác tới 99%</h2>
              <p className="ai-desc">
                Trợ lý AI của chúng tôi phân tích hình ảnh y tế, dữ liệu bệnh án điện tử để đưa ra các dự báo sức khỏe trong tương lai, giúp bác sĩ phát hiện mầm bệnh ngay cả khi chưa có triệu chứng.
              </p>
              
              <div className="feature-list">
                <div className="feature-item">
                  <div className="f-icon"><ThunderboltOutlined /></div>
                  <div className="f-text">
                    <h4>Phân tích theo thời gian thực</h4>
                    <p>Xử lý hàng nghìn chỉ số trong vài giây.</p>
                  </div>
                </div>
                <div className="feature-item">
                  <div className="f-icon"><SafetyCertificateOutlined /></div>
                  <div className="f-text">
                    <h4>Bảo mật cấp độ Quân đội</h4>
                    <p>Dữ liệu y tế được mã hóa End-to-End.</p>
                  </div>
                </div>
                <div className="feature-item">
                  <div className="f-icon"><RocketOutlined /></div>
                  <div className="f-text">
                    <h4>Cập nhật liên tục</h4>
                    <p>Mô hình AI tự học từ các chuyên gia y tế hàng đầu.</p>
                  </div>
                </div>
              </div>
              
              <Button type="primary" size="large" className="ai-btn">
                Tìm hiểu thêm về công nghệ
              </Button>
            </motion.div>
          </Col>
          <Col xs={24} md={12}>
            <motion.div
              className="ai-visual"
              initial={{ opacity: 0, scale: 0.8 }}
              whileInView={{ opacity: 1, scale: 1 }}
              viewport={{ once: true }}
              transition={{ duration: 0.8 }}
            >
              <div className="ai-scanner-box">
                <div className="scanner-line"></div>
                <img src="https://images.unsplash.com/photo-1530497610245-94d3c16cda28?ixlib=rb-4.0.3&auto=format&fit=crop&w=600&q=80" alt="AI Medical Analysis" className="ai-img" />
                <div className="ai-overlay-data">
                  <div className="data-row">Analysis: Normal</div>
                  <div className="data-row">Confidence: 99.8%</div>
                  <div className="data-row">Processing... [OK]</div>
                </div>
              </div>
            </motion.div>
          </Col>
        </Row>
      </div>
    </section>
  );
};

export default AIFeatures;
