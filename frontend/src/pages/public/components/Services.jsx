import React from 'react';
import { Card, Row, Col } from 'antd';
import { motion } from 'framer-motion';
import { MedicineBoxOutlined, FileTextOutlined, ExperimentOutlined, VideoCameraOutlined, RobotOutlined } from '@ant-design/icons';
import './Services.css';

const services = [
  { id: 1, title: 'Khám Nội Trú / Ngoại Trú', desc: 'Dịch vụ khám chữa bệnh tiêu chuẩn quốc tế với hệ thống phòng bệnh tiện nghi.', icon: <MedicineBoxOutlined /> },
  { id: 2, title: 'Đơn Thuốc Điện Tử', desc: 'Quản lý và cấp phát thuốc tự động qua app, nhắc nhở uống thuốc thông minh.', icon: <FileTextOutlined /> },
  { id: 3, title: 'Xét Nghiệm Kỹ Thuật Cao', desc: 'Hệ thống labo tự động hoàn toàn, trả kết quả nhanh chóng qua ứng dụng.', icon: <ExperimentOutlined /> },
  { id: 4, title: 'Telemedicine', desc: 'Khám bệnh trực tuyến với bác sĩ chuyên khoa mọi lúc, mọi nơi.', icon: <VideoCameraOutlined /> },
  { id: 5, title: 'Khám Bệnh bằng AI', desc: 'Chẩn đoán sơ bộ bằng trí tuệ nhân tạo với độ chính xác cao.', icon: <RobotOutlined /> },
];

const Services = () => {
  return (
    <section id="services" className="services-section">
      <div className="section-container">
        <motion.div
          initial={{ opacity: 0, y: 30 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
        >
          <h2 className="section-title">Dịch Vụ Cốt Lõi</h2>
          <p className="section-subtitle">
            Hệ thống NovaCare cung cấp giải pháp chăm sóc sức khỏe toàn diện, kết hợp công nghệ hiện đại vào từng khâu khám chữa bệnh.
          </p>
        </motion.div>

        <Row gutter={[24, 24]} justify="center">
          {services.map((service, index) => (
            <Col xs={24} sm={12} md={8} key={service.id}>
              <motion.div
                whileHover={{ y: -10 }}
                initial={{ opacity: 0, y: 20 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, margin: "-50px" }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                className="service-card-wrapper"
              >
                <Card className="service-card" bordered={false}>
                  <div className="service-icon">{service.icon}</div>
                  <h3 className="service-title">{service.title}</h3>
                  <p className="service-desc">{service.desc}</p>
                </Card>
              </motion.div>
            </Col>
          ))}
        </Row>
      </div>
    </section>
  );
};

export default Services;
