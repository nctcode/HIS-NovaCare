import React from 'react';
import { Row, Col, Card } from 'antd';
import { motion } from 'framer-motion';
import './Doctors.css';

const doctorList = [
  {
    id: 1,
    name: 'PGS. TS. Trần Văn Khang',
    specialty: 'Chuyên khoa Tim mạch',
    image: 'https://images.unsplash.com/photo-1612349317150-e410f624c427?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80',
    desc: 'Hơn 20 năm kinh nghiệm trong phẫu thuật tim mạch và điều trị các bệnh lý phức tạp.'
  },
  {
    id: 2,
    name: 'BS. CKII Lê Thị Hương',
    specialty: 'Nội tiết - Tiểu đường',
    image: 'https://images.unsplash.com/photo-1594824436998-dd40e4e29d9f?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80',
    desc: 'Chuyên gia hàng đầu về các bệnh lý nội tiết, ứng dụng AI trong kiểm soát đường huyết.'
  },
  {
    id: 3,
    name: 'TS. BS Phạm Hoàng Hải',
    specialty: 'Ngoại Thần kinh',
    image: 'https://images.unsplash.com/photo-1622253692010-333f2da6031d?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80',
    desc: 'Thành viên Hiệp hội Phẫu thuật Thần kinh Quốc tế, chuyên gia mổ nội soi não.'
  },
  {
    id: 4,
    name: 'BS. CKI Nguyễn Mai Lan',
    specialty: 'Nhi khoa',
    image: 'https://images.unsplash.com/photo-1559839734-2b71ea197ec2?ixlib=rb-4.0.3&auto=format&fit=crop&w=400&q=80',
    desc: 'Bác sĩ tận tâm, yêu trẻ, áp dụng các phương pháp điều trị tiên tiến ít dùng kháng sinh.'
  }
];

const Doctors = () => {
  return (
    <section id="doctors" className="doctors-section">
      <div className="section-container">
        <motion.div
          initial={{ opacity: 0, y: 30 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          transition={{ duration: 0.6 }}
        >
          <h2 className="section-title">Đội Ngũ Bác Sĩ Chuyên Gia</h2>
          <p className="section-subtitle">
            Hội tụ những chuyên gia y tế hàng đầu với trình độ chuyên môn cao, tận tâm với nghề và ứng dụng nhuần nhuyễn các công nghệ mới.
          </p>
        </motion.div>

        <Row gutter={[32, 32]}>
          {doctorList.map((doc, index) => (
            <Col xs={24} sm={12} lg={6} key={doc.id}>
              <motion.div
                initial={{ opacity: 0, scale: 0.9 }}
                whileInView={{ opacity: 1, scale: 1 }}
                viewport={{ once: true, margin: "-50px" }}
                transition={{ duration: 0.5, delay: index * 0.1 }}
                className="doctor-card-wrapper"
              >
                <Card 
                  hoverable
                  className="doctor-card"
                  cover={<div className="doctor-img" style={{ backgroundImage: `url(${doc.image})` }}></div>}
                >
                  <div className="doctor-info">
                    <div className="doctor-specialty">{doc.specialty}</div>
                    <h3 className="doctor-name">{doc.name}</h3>
                    <p className="doctor-desc">{doc.desc}</p>
                  </div>
                </Card>
              </motion.div>
            </Col>
          ))}
        </Row>
      </div>
    </section>
  );
};

export default Doctors;
