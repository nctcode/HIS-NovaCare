import React, { useState } from 'react';
import { 
  Select, Avatar, Badge, Tag, Input, Tabs, Button, Card, Row, Col, Typography, Space, List, Timeline
} from 'antd';
import { 
  RiseOutlined, InfoCircleOutlined, RightOutlined, 
  MessageOutlined, UserOutlined, CalendarOutlined,
  TeamOutlined, AppstoreOutlined, HistoryOutlined, SettingOutlined,
  HomeOutlined, BellOutlined, CheckCircleOutlined, WarningOutlined
} from '@ant-design/icons';
import { useAuth } from '../../../context/AuthContext';
import './DoctorDashboard.css';

const { Option } = Select;
const { Title, Text } = Typography;

const DoctorDashboard = () => {
  const { user } = useAuth();
  const [note, setNote] = useState('');
  
  const todayAppointments = [
    { id: 1, name: 'Nguyễn Văn Hùng', type: 'Khám ung thư', time: '08:00', avatar: 'H' },
    { id: 2, name: 'Nguyễn Văn Hùng', type: 'Khám nội tổng quát', time: '10:00', avatar: 'H' },
    { id: 3, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', time: '13:00', avatar: 'H' },
    { id: 4, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', time: '13:00', avatar: 'H' }
  ];

  const weekDays = [
    { dayName: 'T3', date: '24' },
    { dayName: 'T4', date: '25' },
    { dayName: 'T5', date: '26' },
    { dayName: 'T6', date: '27' },
    { dayName: 'T7', date: '28', active: true },
    { dayName: 'CN', date: '29' }
  ];

  const recentPatients = [
    { id: 1, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', date: '24/08/2024' },
    { id: 2, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', date: '24/08/2024' },
    { id: 3, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', date: '24/08/2024' },
    { id: 4, name: 'Nguyễn Văn Hùng', type: 'Khám dinh dưỡng', date: '24/08/2024' }
  ];

  const notifications = [
    {
      id: 1,
      name: 'Nguyễn Văn Hùng',
      dept: 'Khám nội tổng quát',
      tag: 'Xét nghiệm máu',
      tagColor: 'green',
      desc: 'Có kết quả xét nghiệm: Dương tính với virus'
    },
    {
      id: 2,
      name: 'Nguyễn Văn Hùng',
      dept: 'Khám nội tổng quát',
      tag: 'Xét nghiệm tiểu đường',
      tagColor: 'red',
      desc: 'Hẹn lấy kết quả: 09:00 T3, 24/08/2024'
    }
  ];

  return (
    <div className="doctor-dashboard-container">
      <Row gutter={[24, 24]}>
        {/* LEFT COLUMN */}
        <Col xs={24} lg={17}>
          <Space direction="vertical" size={24} style={{ width: '100%' }}>
            
            {/* Chart Card */}
            <Card className="dashboard-card glass-panel shadow-sm">
              <div className="chart-header">
                <div className="chart-title-area">
                  <span className="chart-main-title">Thống kê bệnh nhân đã khám</span>
                  <div className="chart-stats">
                    <span className="total-label">Tổng : 272 bệnh nhân</span>
                    <Tag color="success" className="trend-tag">
                      <RiseOutlined /> 6%
                    </Tag>
                  </div>
                </div>
                <div className="chart-legend-area">
                  <div className="legend-items">
                    <span className="legend-item">
                      <span className="legend-dot green"></span> Khám tại cơ sở
                    </span>
                    <span className="legend-item">
                      <span className="legend-dot orange"></span> Khám tại nhà
                    </span>
                  </div>
                  <Select defaultValue="6-months" className="time-select" bordered={false}>
                    <Option value="6-months">6 tháng qua</Option>
                    <Option value="3-months">3 tháng qua</Option>
                    <Option value="1-year">1 năm qua</Option>
                  </Select>
                </div>
              </div>

              {/* Responsive SVG Chart */}
              <div className="chart-container">
                <svg className="svg-chart" viewBox="0 0 600 240" preserveAspectRatio="none">
                  {/* Grid Lines */}
                  <line x1="50" y1="40" x2="550" y2="40" className="chart-grid-line" />
                  <text x="45" y="44" className="chart-y-label">30 người</text>

                  <line x1="50" y1="100" x2="550" y2="100" className="chart-grid-line" />
                  <text x="45" y="104" className="chart-y-label">20 người</text>

                  <line x1="50" y1="160" x2="550" y2="160" className="chart-grid-line" />
                  <text x="45" y="164" className="chart-y-label">10 người</text>

                  {/* Gradient Grids */}
                  <defs>
                    <linearGradient id="green-grad" x1="0%" y1="0%" x2="0%" y2="100%">
                      <stop offset="0%" stopColor="#2ecc71" stopOpacity="0.25" />
                      <stop offset="100%" stopColor="#2ecc71" stopOpacity="0" />
                    </linearGradient>
                    <linearGradient id="orange-grad" x1="0%" y1="0%" x2="0%" y2="100%">
                      <stop offset="0%" stopColor="#faad14" stopOpacity="0.2" />
                      <stop offset="100%" stopColor="#faad14" stopOpacity="0" />
                    </linearGradient>
                  </defs>

                  {/* Fills under lines */}
                  <path d="M 50 220 L 50 96 L 150 108 L 250 90 L 350 66 L 450 48 L 550 78 L 550 220 Z" fill="url(#green-grad)" />
                  <path d="M 50 220 L 50 148 L 150 130 L 250 118 L 350 114 L 450 108 L 550 90 L 550 220 Z" fill="url(#orange-grad)" />

                  {/* Line 1: Khám tại cơ sở (Green) */}
                  <path 
                    d="M 50 96 L 150 108 L 250 90 L 350 66 L 450 48 L 550 78" 
                    fill="none" 
                    stroke="#2ecc71" 
                    strokeWidth="3.5"
                    strokeLinecap="round"
                  />
                  
                  {/* Line 2: Khám tại nhà (Yellow/Orange) */}
                  <path 
                    d="M 50 148 L 150 130 L 250 118 L 350 114 L 450 108 L 550 90" 
                    fill="none" 
                    stroke="#faad14" 
                    strokeWidth="3.5"
                    strokeLinecap="round"
                  />

                  {/* Dots on Line 1 (Green) */}
                  <circle cx="50" cy="96" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />
                  <circle cx="150" cy="108" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />
                  <circle cx="250" cy="90" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />
                  <circle cx="350" cy="66" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />
                  <circle cx="450" cy="48" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />
                  <circle cx="550" cy="78" r="5" fill="#2ecc71" stroke="#fff" strokeWidth="2" />

                  {/* Dots on Line 2 (Orange) */}
                  <circle cx="50" cy="148" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                  <circle cx="150" cy="130" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                  <circle cx="250" cy="118" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                  <circle cx="350" cy="114" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                  <circle cx="450" cy="108" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                  <circle cx="550" cy="90" r="5" fill="#faad14" stroke="#fff" strokeWidth="2" />
                </svg>

                {/* X Axis Labels */}
                <div className="chart-x-labels">
                  <span>Tháng 1</span>
                  <span>Tháng 2</span>
                  <span>Tháng 3</span>
                  <span>Tháng 4</span>
                  <span>Tháng 5</span>
                  <span>Tháng 6</span>
                </div>
              </div>
            </Card>

            {/* Bottom Row: Recent Patients & Notifications */}
            <Row gutter={24}>
              {/* Recent Patients */}
              <Col xs={24} md={12}>
                <Card 
                  className="dashboard-card glass-panel shadow-sm"
                  title={<span className="section-card-title">Các bệnh nhân đã khám</span>}
                  extra={<Button type="link" className="view-more-btn">Xem thêm <RightOutlined /></Button>}
                >
                  <div className="patients-list">
                    {recentPatients.map((patient) => (
                      <div className="patient-item" key={patient.id}>
                        <div className="patient-info">
                          <Avatar icon={<UserOutlined />} className="patient-avatar-green" />
                          <div className="patient-details">
                            <span className="patient-name">{patient.name}</span>
                            <span className="patient-sub">{patient.type}</span>
                          </div>
                        </div>
                        <div className="patient-action">
                          <span className="patient-date">{patient.date}</span>
                          <Button type="link" className="info-link">Thông tin <RightOutlined /></Button>
                        </div>
                      </div>
                    ))}
                  </div>
                </Card>
              </Col>

              {/* Notifications */}
              <Col xs={24} md={12}>
                <Card 
                  className="dashboard-card glass-panel shadow-sm notification-card"
                  title={<span className="section-card-title">Thông báo quan trọng</span>}
                >
                  <Tabs defaultActiveKey="1" className="noti-tabs" centered>
                    <Tabs.TabPane tab="Xét nghiệm mới" key="1">
                      <div className="notifications-list">
                        {notifications.map((noti) => (
                          <div className="noti-item" key={noti.id}>
                            <div className="noti-header">
                              <div className="noti-doctor">
                                <Avatar icon={<UserOutlined />} className="noti-avatar" />
                                <div className="noti-doctor-info">
                                  <span className="noti-name">{noti.name}</span>
                                  <span className="noti-sub">{noti.dept}</span>
                                </div>
                              </div>
                              <Tag color={noti.tagColor === 'green' ? 'success' : 'error'} className="noti-tag">
                                {noti.tag}
                              </Tag>
                            </div>
                            <div className="noti-body">
                              <p className="noti-text">{noti.desc}</p>
                            </div>
                          </div>
                        ))}
                      </div>
                    </Tabs.TabPane>
                    <Tabs.TabPane tab="Lịch khám mới" key="2">
                      <div className="empty-tab-content">
                        <Text type="secondary">Không có lịch khám mới nào.</Text>
                      </div>
                    </Tabs.TabPane>
                    <Tabs.TabPane tab="Nhắc nhở" key="3">
                      <div className="empty-tab-content">
                        <Text type="secondary">Không có nhắc nhở nào.</Text>
                      </div>
                    </Tabs.TabPane>
                  </Tabs>
                </Card>
              </Col>
            </Row>

          </Space>
        </Col>

        {/* RIGHT COLUMN */}
        <Col xs={24} lg={7}>
          <Space direction="vertical" size={24} style={{ width: '100%' }}>
            
            {/* Today Appointments */}
            <Card 
              className="dashboard-card glass-panel shadow-sm right-panel-card"
              title={<span className="section-card-title">Lịch hẹn hôm nay</span>}
              extra={
                <div className="right-panel-tags">
                  <Tag color="blue" className="status-badge">Đang chờ: 4</Tag>
                  <Tag color="orange" className="status-badge">Tại nhà</Tag>
                </div>
              }
            >
              <div className="appointments-list-today">
                {todayAppointments.map((app) => (
                  <div className="today-app-item" key={app.id}>
                    <div className="today-app-left">
                      <Avatar icon={<UserOutlined />} className="app-avatar" />
                      <div className="today-app-info">
                        <span className="today-app-name">{app.name}</span>
                        <span className="today-app-sub">{app.type}</span>
                      </div>
                    </div>
                    <div className="today-app-right">
                      <span className="today-app-time">{app.time}</span>
                      <Button type="link" className="info-link">Thông tin <RightOutlined /></Button>
                    </div>
                  </div>
                ))}
              </div>
            </Card>

            {/* Weekly Appointments & Details */}
            <Card 
              className="dashboard-card glass-panel shadow-sm right-panel-card"
              title={<span className="section-card-title">Lịch hẹn trong tuần</span>}
              extra={
                <div className="right-panel-tags">
                  <Tag color="blue" className="status-badge">Đang chờ: 10</Tag>
                  <Tag color="success" className="status-badge">Cơ sở 1</Tag>
                </div>
              }
            >
              {/* Week Calendar */}
              <div className="week-calendar-grid">
                {weekDays.map((day, idx) => (
                  <div className={`calendar-day ${day.active ? 'active' : ''}`} key={idx}>
                    <span className="day-name">{day.dayName}</span>
                    <span className="day-num">{day.date}</span>
                  </div>
                ))}
              </div>

              {/* Selected Appointment Detail */}
              <div className="selected-appointment-box">
                <div className="selected-app-header">
                  <div className="selected-app-profile">
                    <Avatar icon={<UserOutlined />} className="selected-app-avatar" />
                    <div className="selected-app-info">
                      <span className="selected-app-name">Nguyễn Văn Hùng</span>
                      <span className="selected-app-sub">Khám nội tổng quát</span>
                    </div>
                  </div>
                  <Tag color="success" className="facility-badge">Cơ sở 1</Tag>
                </div>

                <div className="selected-app-time-detail">
                  <span className="time-label">Lịch hẹn</span>
                  <span className="time-value">T7, 28/08/2024 08:00 - 08:50</span>
                </div>

                <div className="selected-app-note">
                  <span className="note-label">Ghi chú</span>
                  <Input.TextArea 
                    rows={2} 
                    value={note}
                    onChange={(e) => setNote(e.target.value)}
                    placeholder="Để lại lời nhắn của bạn."
                    className="note-textarea"
                  />
                </div>
              </div>

              {/* Other Appointments List */}
              <div className="other-appointments-list">
                <div className="other-app-item">
                  <div className="other-app-left">
                    <Avatar icon={<UserOutlined />} className="other-app-avatar" />
                    <div className="other-app-info">
                      <span className="other-app-name">Nguyễn Văn Hùng</span>
                      <span className="other-app-sub">Tầm soát ung thư</span>
                    </div>
                  </div>
                  <Tag color="success" className="facility-badge">Cơ sở 1</Tag>
                </div>
              </div>
            </Card>

          </Space>
        </Col>
      </Row>
    </div>
  );
};

export default DoctorDashboard;
