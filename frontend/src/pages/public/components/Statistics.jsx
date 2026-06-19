import React from 'react';
import CountUp from 'react-countup';
import { Row, Col } from 'antd';
import { motion } from 'framer-motion';
import { TeamOutlined, UserOutlined, CheckCircleOutlined, TrophyOutlined } from '@ant-design/icons';
import './Statistics.css';

const statData = [
  { id: 1, title: 'Bác sĩ chuyên khoa', count: 120, suffix: '+', icon: <TeamOutlined /> },
  { id: 2, title: 'Bệnh nhân hài lòng', count: 50000, suffix: '+', icon: <UserOutlined /> },
  { id: 3, title: 'Ca điều trị thành công', count: 15000, suffix: '+', icon: <CheckCircleOutlined /> },
  { id: 4, title: 'Giải thưởng y tế', count: 25, suffix: '', icon: <TrophyOutlined /> },
];

const Statistics = () => {
  return (
    <section className="statistics-section">
      <div className="section-container">
        <Row gutter={[32, 32]}>
          {statData.map((stat, index) => (
            <Col xs={12} md={6} key={stat.id}>
              <motion.div 
                className="stat-box"
                initial={{ opacity: 0, y: 20 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true, margin: "-50px" }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
              >
                <div className="stat-icon-wrapper">{stat.icon}</div>
                <div className="stat-number">
                  {stat.count}
                  {stat.suffix}
                </div>
                <div className="stat-title">{stat.title}</div>
              </motion.div>
            </Col>
          ))}
        </Row>
      </div>
    </section>
  );
};

export default Statistics;
