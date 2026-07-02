import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Typography, Select, Timeline, Badge, Button, Spin } from 'antd';
import { 
  TeamOutlined, AppstoreOutlined, HomeOutlined, UserOutlined, 
  HistoryOutlined, CheckCircleOutlined, InfoCircleOutlined, WarningOutlined,
  SettingOutlined
} from '@ant-design/icons';
import { useAuth } from '../../../context/AuthContext';
import axiosClient from '../../../services/api';
import './AdminDashboard.css';

const { Title, Text } = Typography;
const { Option } = Select;

const AdminDashboard = () => {
  const { user } = useAuth();
  const [statsData, setStatsData] = useState({
    doctorsCount: 5,
    departmentsCount: 5,
    roomsCount: 6,
    patientsCount: 10
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const [docs, depts, rms, pts] = await Promise.all([
          axiosClient.get('/staff/doctors').catch(() => []),
          axiosClient.get('/master/departments').catch(() => []),
          axiosClient.get('/master/rooms').catch(() => []),
          axiosClient.get('/patients').catch(() => [])
        ]);
        
        setStatsData({
          doctorsCount: Array.isArray(docs) ? docs.length : 5,
          departmentsCount: Array.isArray(depts) ? depts.length : 5,
          roomsCount: Array.isArray(rms) ? rms.length : 6,
          patientsCount: Array.isArray(pts) ? pts.length : 10
        });
      } catch (error) {
        console.error('Failed to load dashboard stats:', error);
      } finally {
        setLoading(false);
      }
    };
    fetchStats();
  }, []);

  const stats = [
    { title: 'Tổng bác sĩ', value: statsData.doctorsCount, icon: <TeamOutlined />, color: '#1890ff', sub: 'Bác sĩ có chứng chỉ' },
    { title: 'Khoa chuyên khoa', value: statsData.departmentsCount, icon: <AppstoreOutlined />, color: '#52c41a', sub: 'Khoa lâm sàng & cận lâm sàng' },
    { title: 'Phòng hoạt động', value: statsData.roomsCount, icon: <HomeOutlined />, color: '#faad14', sub: 'Phòng bệnh & phòng khám trực' },
    { title: 'Lượt bệnh nhân', value: statsData.patientsCount, icon: <UserOutlined />, color: '#f5222d', sub: 'Hồ sơ bệnh nhân đăng ký' }
  ];

  const recentLogs = [
    { id: 1, action: 'Thêm chuyên khoa mới', desc: 'Đã tạo chuyên khoa "Tim mạch học" thành công', time: '10 phút trước', user: 'admin', type: 'success' },
    { id: 2, action: 'Cấu hình phòng trực', desc: 'Đã thiết lập phòng khám P204 hoạt động lâm sàng', time: '1 giờ trước', user: 'admin', type: 'info' },
    { id: 3, action: 'Sao lưu dữ liệu tự động', desc: 'Sao lưu DB "his_master_db" và "his_schedule_db" định kỳ', time: '3 giờ trước', user: 'system', type: 'success' },
    { id: 4, action: 'Cấp tài khoản Bác sĩ', desc: 'Tạo tài khoản thành công cho BS. Nguyễn Quốc Nam', time: 'Hôm qua', user: 'admin', type: 'warning' }
  ];

  return (
    <div className="admin-dashboard-container" style={{ padding: '8px 32px 32px' }}>
      {/* Quick Stats Grid */}
      <Row gutter={[24, 24]} style={{ marginBottom: 24 }}>
        {stats.map((stat, idx) => (
          <Col xs={24} sm={12} lg={6} key={idx}>
            <Card className="dashboard-card glass-panel shadow-sm stat-item-card" bodyStyle={{ padding: '20px' }}>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
                <span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-secondary)' }}>{stat.title}</span>
                <div style={{ 
                  width: '36px', height: '36px', borderRadius: '8px', 
                  backgroundColor: `${stat.color}15`, color: stat.color,
                  display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '18px'
                }}>
                  {stat.icon}
                </div>
              </div>
              <div style={{ fontSize: '2rem', fontWeight: 700, color: 'var(--text-primary)', marginBottom: 4 }}>{stat.value}</div>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>{stat.sub}</div>
            </Card>
          </Col>
        ))}
      </Row>

      <Row gutter={[24, 24]}>
        {/* Statistics Chart */}
        <Col xs={24} lg={16}>
          <Card 
            className="dashboard-card glass-panel shadow-sm"
            title={<span className="section-card-title">Thống kê hoạt động toàn viện</span>}
            extra={
              <Select defaultValue="week" className="time-select" bordered={false}>
                <Option value="week">Tuần này</Option>
                <Option value="month">Tháng này</Option>
              </Select>
            }
          >
            {/* Visual SVG Bar Chart represent clinic loads */}
            <div className="chart-container" style={{ marginTop: 12 }}>
              <svg className="svg-chart" viewBox="0 0 600 220" preserveAspectRatio="none">
                <line x1="50" y1="40" x2="550" y2="40" className="chart-grid-line" />
                <text x="45" y="44" className="chart-y-label">100%</text>

                <line x1="50" y1="100" x2="550" y2="100" className="chart-grid-line" />
                <text x="45" y="104" className="chart-y-label">50%</text>

                <line x1="50" y1="160" x2="550" y2="160" className="chart-grid-line" />
                <text x="45" y="164" className="chart-y-label">0%</text>

                {/* Bars representing daily loads */}
                <rect x="80" y="80" width="30" height="100" rx="4" fill="#1890ff" opacity="0.85" />
                <rect x="160" y="60" width="30" height="120" rx="4" fill="#52c41a" opacity="0.85" />
                <rect x="240" y="100" width="30" height="80" rx="4" fill="#faad14" opacity="0.85" />
                <rect x="320" y="50" width="30" height="130" rx="4" fill="#1890ff" opacity="0.85" />
                <rect x="400" y="70" width="30" height="110" rx="4" fill="#52c41a" opacity="0.85" />
                <rect x="480" y="40" width="30" height="140" rx="4" fill="#f5222d" opacity="0.85" />
              </svg>

              <div className="chart-x-labels" style={{ paddingLeft: '45px' }}>
                <span>Thứ 2</span>
                <span>Thứ 3</span>
                <span>Thứ 4</span>
                <span>Thứ 5</span>
                <span>Thứ 6</span>
                <span>Thứ 7</span>
              </div>
            </div>
          </Card>
        </Col>

        {/* Audit Log Timeline */}
        <Col xs={24} lg={8}>
          <Card 
            className="dashboard-card glass-panel shadow-sm"
            title={<span className="section-card-title">Nhật ký vận hành</span>}
            extra={<Button type="link" className="view-more-btn" icon={<HistoryOutlined />}>Xem log</Button>}
          >
            <Timeline mode="left" style={{ marginTop: 16 }}>
              {recentLogs.map((log) => (
                <Timeline.Item 
                  key={log.id} 
                  label={<small style={{ color: 'gray' }}>{log.time}</small>}
                  dot={
                    log.type === 'success' ? <CheckCircleOutlined style={{ color: '#52c41a' }} /> :
                    log.type === 'info' ? <InfoCircleOutlined style={{ color: '#1890ff' }} /> :
                    log.type === 'warning' ? <WarningOutlined style={{ color: '#faad14' }} /> :
                    <SettingOutlined />
                  }
                >
                  <div style={{ textAlign: 'left' }}>
                    <strong style={{ fontSize: '0.85rem' }}>{log.action}</strong>
                    <p style={{ margin: '2px 0 0', fontSize: '0.75rem', color: 'var(--text-secondary)' }}>
                      {log.desc} <span style={{ color: 'gray' }}>({log.user})</span>
                    </p>
                  </div>
                </Timeline.Item>
              ))}
            </Timeline>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default AdminDashboard;
