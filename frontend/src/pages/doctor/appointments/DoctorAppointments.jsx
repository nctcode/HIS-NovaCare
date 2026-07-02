import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, DatePicker, Space, Tag, Popconfirm,
  notification, Row, Col, Typography, Empty, Avatar, Modal, Descriptions
} from 'antd';
import {
  CalendarOutlined, CheckCircleOutlined, UserOutlined, ClockCircleOutlined,
  SearchOutlined, FileTextOutlined, InfoCircleOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { appointmentApi } from '../../../services/appointmentApi';
import './DoctorAppointments.css';

const { Title, Text } = Typography;

const DoctorAppointments = () => {
  const { user } = useAuth();
  const doctorId = user?.profileId;

  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [filterDate, setFilterDate] = useState(dayjs());

  // Detail Modal
  const [detailModalOpen, setDetailModalOpen] = useState(false);
  const [selectedRecord, setSelectedRecord] = useState(null);

  // Fetch doctor's appointments
  const fetchAppointments = useCallback(async () => {
    if (!doctorId || !filterDate) return;
    setLoading(true);
    try {
      const formattedDate = filterDate.format('YYYY-MM-DD');
      const data = await appointmentApi.getDoctorAppointments(doctorId, formattedDate);
      setAppointments(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch hẹn',
        description: 'Không thể kết nối lịch khám của bạn.'
      });
    } finally {
      setLoading(false);
    }
  }, [doctorId, filterDate]);

  useEffect(() => {
    fetchAppointments();
  }, [fetchAppointments]);

  // Complete Appointment (CHECKED_IN -> COMPLETED)
  const handleComplete = async (id) => {
    try {
      await appointmentApi.updateStatus(id, 'COMPLETED');
      notification.success({
        message: 'Khám hoàn thành',
        description: 'Lịch hẹn đã được đánh dấu Hoàn thành.'
      });
      fetchAppointments();
    } catch (err) {
      notification.error({
        message: 'Lỗi xử lý',
        description: err.response?.data?.message || 'Không thể hoàn thành lịch khám.'
      });
    }
  };

  const handleOpenDetail = (record) => {
    setSelectedRecord(record);
    setDetailModalOpen(true);
  };

  const renderStatus = (status, record) => {
    let color = 'default';
    switch (status) {
      case 'PENDING': color = 'orange'; break;
      case 'CONFIRMED': color = 'blue'; break;
      case 'CHECKED_IN': color = 'green'; break;
      case 'COMPLETED': color = 'default'; break;
      case 'CANCELLED': color = 'red'; break;
      case 'NO_SHOW': color = 'volcano'; break;
      default: color = 'default';
    }
    return <Tag color={color}>{record.statusDisplay || status}</Tag>;
  };

  const columns = [
    {
      title: 'Mã lịch',
      dataIndex: 'appointmentCode',
      key: 'appointmentCode',
      render: (code) => <Text strong className="code-text">{code}</Text>,
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      render: (name, record) => (
        <Space>
          <Avatar icon={<UserOutlined />} className="patient-avatar-small-doc" />
          <div>
            <div><Text strong>{name}</Text></div>
            <Text type="secondary" style={{ fontSize: '0.8rem' }}>SĐT: {record.patientPhone || 'N/A'}</Text>
          </div>
        </Space>
      ),
    },
    {
      title: 'Giờ hẹn',
      dataIndex: 'slotTime',
      key: 'slotTime',
      render: (time) => <Text><ClockCircleOutlined /> {time.substring(0, 5)}</Text>,
    },
    {
      title: 'Lý do khám',
      dataIndex: 'reason',
      key: 'reason',
      ellipsis: true,
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      render: renderStatus,
    },
    {
      title: 'Thao tác',
      key: 'actions',
      render: (_, record) => {
        return (
          <Space>
            <Button 
              type="link" 
              icon={<EyeOutlinedIcon />} 
              onClick={() => handleOpenDetail(record)}
            >
              Chi tiết
            </Button>
            
            {record.status === 'CHECKED_IN' && (
              <Popconfirm
                title="Hoàn thành buổi khám cho bệnh nhân này?"
                onConfirm={() => handleComplete(record.id)}
                okText="Đồng ý"
                cancelText="Hủy"
              >
                <Button type="primary" size="small" icon={<CheckCircleOutlined />}>
                  Hoàn thành khám
                </Button>
              </Popconfirm>
            )}
          </Space>
        );
      },
    },
  ];

  // Helper custom icon
  function EyeOutlinedIcon() {
    return <FileTextOutlined />;
  }

  return (
    <div className="doctor-appointments-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Danh sách lịch hẹn khám của tôi</Title>
          <Text type="secondary">Xem danh sách bệnh nhân đặt lịch hẹn và thực hiện check-out khi hoàn thành buổi khám.</Text>
        </div>
      </div>

      {/* Filter date */}
      <Card className="glass-panel filter-card shadow-sm" style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} sm={12} md={8}>
            <div><Text strong>Chọn ngày làm việc</Text></div>
            <DatePicker 
              format="DD/MM/YYYY" 
              style={{ width: '100%', marginTop: 8 }} 
              value={filterDate}
              onChange={(date) => setFilterDate(date)}
              allowClear={false}
            />
          </Col>
          <Col xs={24} sm={12} md={4} style={{ display: 'flex', alignItems: 'flex-end' }}>
            <Button 
              type="default" 
              icon={<SearchOutlined />} 
              onClick={fetchAppointments} 
              style={{ width: '100%', height: '38px', marginTop: '28px' }}
            >
              Tìm kiếm
            </Button>
          </Col>
        </Row>
      </Card>

      <Card className="glass-panel table-card shadow-sm">
        <Table
          columns={columns}
          dataSource={appointments}
          rowKey="id"
          loading={loading}
          locale={{ emptyText: <Empty description="Hôm nay bạn không có lịch hẹn khám nào." /> }}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      {/* Details Modal */}
      <Modal
        title={
          <div className="modal-header-title">
            <InfoCircleOutlined /> <span>Chi tiết lịch hẹn khám</span>
          </div>
        }
        open={detailModalOpen}
        onCancel={() => setDetailModalOpen(false)}
        footer={[
          <Button key="close" onClick={() => setDetailModalOpen(false)}>Đóng</Button>
        ]}
        width={600}
      >
        {selectedRecord && (
          <Descriptions bordered column={1} className="details-descriptions" style={{ marginTop: '20px' }}>
            <Descriptions.Item label="Mã lịch hẹn">
              <Text strong style={{ color: 'var(--primary-color)' }}>{selectedRecord.appointmentCode}</Text>
            </Descriptions.Item>
            <Descriptions.Item label="Họ tên bệnh nhân">
              <Text strong>{selectedRecord.patientName}</Text>
            </Descriptions.Item>
            <Descriptions.Item label="Số điện thoại liên hệ">
              {selectedRecord.patientPhone || 'N/A'}
            </Descriptions.Item>
            <Descriptions.Item label="Email">
              {selectedRecord.patientEmail || 'N/A'}
            </Descriptions.Item>
            <Descriptions.Item label="Ngày giờ khám">
              {dayjs(selectedRecord.appointmentDate).format('DD/MM/YYYY')} - Khung {selectedRecord.slotTime.substring(0, 5)}
            </Descriptions.Item>
            <Descriptions.Item label="Lý do khám">
              {selectedRecord.reason}
            </Descriptions.Item>
            <Descriptions.Item label="Trạng thái">
              {renderStatus(selectedRecord.status, selectedRecord)}
            </Descriptions.Item>
          </Descriptions>
        )}
      </Modal>
    </div>
  );
};

export default DoctorAppointments;
