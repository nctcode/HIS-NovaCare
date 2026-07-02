import React from 'react';
import { Card, Space, Avatar, Button, Typography, Divider, Row, Col, Statistic } from 'antd';
import { 
  UserOutlined, CalendarOutlined, MessageOutlined, 
  SolutionOutlined, MedicineBoxOutlined, DollarOutlined, 
  ExperimentOutlined, TeamOutlined, ScheduleOutlined 
} from '@ant-design/icons';
import { useAuth } from '../../context/AuthContext';
import { ROLES, ROLE_LABELS } from '../../utils/roles';
import './PatientDashboard.css';

const { Title, Text } = Typography;

const PatientDashboard = () => {
  const { user } = useAuth();
  
  // Xác định role hiện tại
  const role = user?.roles?.[0] || ROLES.PATIENT;
  const displayName = user?.fullName || user?.username || 'Thành viên';
  const roleLabel = ROLE_LABELS[role] || 'Thành viên';

  // Cấu hình nội dung theo từng vai trò
  const getConfig = () => {
    switch (role) {
      case ROLES.NURSE:
        return {
          title: `Chào mừng trở lại, ĐD. ${displayName}!`,
          sub: `Phân hệ ${roleLabel} - Quản lý chăm sóc & Theo dõi bệnh nhân`,
          desc: 'Tại đây, bạn có thể theo dõi danh sách bệnh nhân nội trú, thực hiện y lệnh của bác sĩ, cập nhật chỉ số sinh tồn và quản lý ca trực của mình.',
          avatarColor: '#13c2c2',
          icon: <TeamOutlined />,
          stats: [
            { label: 'Bệnh nhân cần chăm sóc', value: 8, suffix: 'người' },
            { label: 'Y lệnh chưa thực hiện', value: 5, suffix: 'y lệnh' },
            { label: 'Phòng trực hôm nay', value: 'P302', suffix: '' },
          ],
          actions: [
            { label: 'Danh sách bệnh nhân', icon: <SolutionOutlined />, type: 'primary' },
            { label: 'Xem lịch trực', icon: <ScheduleOutlined /> },
          ]
        };
      case ROLES.RECEPTIONIST:
        return {
          title: `Chào mừng trở lại, LT. ${displayName}!`,
          sub: `Phân hệ ${roleLabel} - Tiếp đón & Phân buồng khám`,
          desc: 'Tại đây, bạn có thể thực hiện tiếp đón bệnh nhân mới, đăng ký thông tin thẻ BHYT, đặt lịch hẹn và phân phòng khám chuyên khoa.',
          avatarColor: '#2f54eb',
          icon: <UserOutlined />,
          stats: [
            { label: 'Bệnh nhân đã tiếp đón', value: 24, suffix: 'người' },
            { label: 'Lịch hẹn hôm nay', value: 12, suffix: 'lượt' },
            { label: 'Phòng khám hoạt động', value: 10, suffix: 'phòng' },
          ],
          actions: [
            { label: 'Tiếp đón bệnh nhân', icon: <SolutionOutlined />, type: 'primary' },
            { label: 'Đặt lịch hẹn mới', icon: <CalendarOutlined /> },
          ]
        };
      case ROLES.PHARMACIST:
        return {
          title: `Chào mừng trở lại, DS. ${displayName}!`,
          sub: `Phân hệ ${roleLabel} - Dược lâm sàng & Quản lý kho thuốc`,
          desc: 'Tại đây, bạn có thể duyệt đơn thuốc điện tử từ bác sĩ, cấp phát thuốc bảo hiểm/dịch vụ và quản lý lượng tồn kho dược phẩm.',
          avatarColor: '#722ed1',
          icon: <MedicineBoxOutlined />,
          stats: [
            { label: 'Đơn thuốc cần duyệt', value: 14, suffix: 'đơn' },
            { label: 'Yêu cầu lĩnh thuốc', value: 3, suffix: 'phiếu' },
            { label: 'Cảnh báo hết hạn', value: 2, suffix: 'loại' },
          ],
          actions: [
            { label: 'Duyệt đơn thuốc', icon: <MedicineBoxOutlined />, type: 'primary' },
            { label: 'Kiểm kho dược phẩm', icon: <SolutionOutlined /> },
          ]
        };
      case ROLES.ACCOUNTANT:
        return {
          title: `Chào mừng trở lại, ${displayName}!`,
          sub: `Phân hệ ${roleLabel} - Thu viện phí & Hóa đơn tài chính`,
          desc: 'Tại đây, bạn có thể thu tiền tạm ứng, quyết toán ra viện, phát hành hóa đơn điện tử và kiểm tra doanh thu dịch vụ.',
          avatarColor: '#fa8c16',
          icon: <DollarOutlined />,
          stats: [
            { label: 'Hóa đơn chờ thanh toán', value: 7, suffix: 'hóa đơn' },
            { label: 'Doanh thu hôm nay', value: '18.4M', suffix: 'đ' },
            { label: 'Phiếu tạm ứng', value: 5, suffix: 'phiếu' },
          ],
          actions: [
            { label: 'Thu viện phí', icon: <DollarOutlined />, type: 'primary' },
            { label: 'Báo cáo doanh thu', icon: <SolutionOutlined /> },
          ]
        };
      case ROLES.LAB_TECH:
        return {
          title: `Chào mừng trở lại, KTV. ${displayName}!`,
          sub: `Phân hệ ${roleLabel} - Xét nghiệm & Chẩn đoán cận lâm sàng`,
          desc: 'Tại đây, bạn có thể tiếp nhận chỉ định cận lâm sàng, nhập kết quả xét nghiệm/siêu âm/X-Quang và chuyển kết quả đến bác sĩ.',
          avatarColor: '#a0d911',
          icon: <ExperimentOutlined />,
          stats: [
            { label: 'Chỉ định chờ tiếp nhận', value: 19, suffix: 'ca' },
            { label: 'Kết quả chờ nhập', value: 6, suffix: 'ca' },
            { label: 'Thiết bị hoạt động', value: 5, suffix: 'máy' },
          ],
          actions: [
            { label: 'Danh sách chỉ định', icon: <ExperimentOutlined />, type: 'primary' },
            { label: 'Nhập kết quả cận lâm sàng', icon: <SolutionOutlined /> },
          ]
        };
      case ROLES.PATIENT:
      default:
        return {
          title: `Chào mừng trở lại, ${displayName}!`,
          sub: `Cổng thông tin sức khỏe cá nhân NovaCare HIS`,
          desc: 'Tại đây, bạn có thể đặt lịch hẹn khám trực tuyến, tra cứu lịch sử bệnh án, hồ sơ chẩn đoán cận lâm sàng, đơn thuốc, và nhận các nhắc nhở chăm sóc sức khỏe trực tiếp từ bác sĩ điều trị.',
          avatarColor: '#52c41a',
          icon: <UserOutlined />,
          stats: [
            { label: 'Lịch khám sắp tới', value: 1, suffix: 'lượt' },
            { label: 'Đơn thuốc hiện tại', value: 2, suffix: 'đơn' },
            { label: 'Kết quả cận lâm sàng', value: 4, suffix: 'kết quả' },
          ],
          actions: [
            { label: 'Đặt lịch khám mới', icon: <CalendarOutlined />, type: 'primary' },
            { label: 'Trò chuyện với AI Assistant', icon: <MessageOutlined /> },
          ]
        };
    }
  };

  const config = getConfig();

  return (
    <div className="patient-dashboard-container" style={{ padding: '8px 32px 32px', textAlign: 'left' }}>
      <Card className="dashboard-card glass-panel shadow-sm" style={{ padding: '24px', marginBottom: '24px' }}>
        <Space direction="vertical" size="middle" style={{ width: '100%' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
            <Avatar size={64} icon={config.icon} style={{ background: config.avatarColor }} />
            <div>
              <Title level={4} style={{ margin: 0 }}>{config.title}</Title>
              <Text type="secondary">{config.sub}</Text>
            </div>
          </div>
          <Divider style={{ margin: '8px 0' }} />
          <p style={{ fontSize: '0.95rem', color: 'var(--text-secondary)' }}>
            {config.desc}
          </p>
          <Space size="middle" style={{ marginTop: '8px' }}>
            {config.actions.map((act, idx) => (
              <Button 
                key={idx} 
                type={act.type || 'default'} 
                icon={act.icon}
                size="large"
              >
                {act.label}
              </Button>
            ))}
          </Space>
        </Space>
      </Card>

      {/* Stats Cards Row */}
      <Row gutter={[24, 24]}>
        {config.stats.map((stat, idx) => (
          <Col xs={24} sm={8} key={idx}>
            <Card className="dashboard-card glass-panel shadow-sm" style={{ padding: '12px 24px' }}>
              <Statistic 
                title={<span style={{ fontSize: '0.85rem', fontWeight: 600, color: 'var(--text-secondary)' }}>{stat.label}</span>}
                value={stat.value}
                suffix={<span style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}> {stat.suffix}</span>}
                valueStyle={{ color: 'var(--text-primary)', fontWeight: 700 }}
              />
            </Card>
          </Col>
        ))}
      </Row>
    </div>
  );
};

export default PatientDashboard;
