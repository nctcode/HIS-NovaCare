import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, DatePicker, Select, Space, Tag, Popconfirm,
  notification, Row, Col, Typography, Empty, Avatar, Tooltip
} from 'antd';
import {
  CalendarOutlined, CheckCircleOutlined, CloseCircleOutlined,
  UserOutlined, ClockCircleOutlined, SearchOutlined, EyeOutlined,
  StopOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { appointmentApi } from '../../../services/appointmentApi';
import { doctorApi } from '../../../services/scheduleApi';
import './ReceptionistAppointments.css';

const { Title, Text } = Typography;
const { Option } = Select;

const ReceptionistAppointments = () => {
  const [appointments, setAppointments] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(false);

  // Filters
  const [filterDate, setFilterDate] = useState(dayjs());
  const [selectedDoctorId, setSelectedDoctorId] = useState(null);
  const [selectedStatus, setSelectedStatus] = useState(null);

  // Fetch appointments for the selected date
  const fetchAppointments = useCallback(async () => {
    if (!filterDate) return;
    setLoading(true);
    try {
      const formattedDate = filterDate.format('YYYY-MM-DD');
      const data = await appointmentApi.getAppointmentsByDate(formattedDate);
      setAppointments(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch hẹn',
        description: 'Không thể kết nối danh sách lịch hẹn.'
      });
    } finally {
      setLoading(false);
    }
  }, [filterDate]);

  // Load doctors metadata
  const fetchDoctors = useCallback(async () => {
    try {
      const data = await doctorApi.getAllDoctors();
      setDoctors(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Failed to load doctors metadata', err);
    }
  }, []);

  useEffect(() => {
    fetchAppointments();
    fetchDoctors();
  }, [fetchAppointments, fetchDoctors]);

  // Update Status
  const handleUpdateStatus = async (id, status) => {
    try {
      await appointmentApi.updateStatus(id, status);
      notification.success({
        message: 'Cập nhật trạng thái thành công',
        description: `Trạng thái đã được chuyển sang.`
      });
      fetchAppointments();
    } catch (err) {
      notification.error({
        message: 'Cập nhật thất bại',
        description: err.response?.data?.message || 'Không thể cập nhật trạng thái lịch hẹn.'
      });
    }
  };

  // Cancel Appointment (DELETE)
  const handleCancel = async (id) => {
    try {
      await appointmentApi.cancelAppointment(id);
      notification.success({
        message: 'Hủy lịch hẹn thành công',
        description: 'Lịch hẹn đã được chuyển sang trạng thái Hủy.'
      });
      fetchAppointments();
    } catch (err) {
      notification.error({
        message: 'Hủy lịch hẹn thất bại',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    }
  };

  // Filter Logic (Client-side filtering for fast UX)
  const filteredData = appointments.filter(app => {
    const matchDoctor = selectedDoctorId ? app.doctorId === selectedDoctorId : true;
    const matchStatus = selectedStatus ? app.status === selectedStatus : true;
    return matchDoctor && matchStatus;
  });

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
          <Avatar icon={<UserOutlined />} className="patient-avatar-small-rec" />
          <div>
            <div><Text strong>{name}</Text></div>
            <Text type="secondary" style={{ fontSize: '0.8rem' }}>SĐT: {record.patientPhone || 'N/A'}</Text>
          </div>
        </Space>
      ),
    },
    {
      title: 'Bác sĩ chuyên khoa',
      dataIndex: 'doctorName',
      key: 'doctorName',
      render: (name, record) => (
        <Space>
          <Avatar icon={<UserOutlined />} className="doctor-avatar-small-rec" />
          <div>
            <div><Text strong>{name}</Text></div>
            <Text type="secondary" style={{ fontSize: '0.8rem' }}>{record.specialty || 'Chuyên khoa'}</Text>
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
      title: 'Điều phối & Thao tác',
      key: 'actions',
      render: (_, record) => {
        return (
          <Space size="small">
            {record.status === 'PENDING' && (
              <Popconfirm
                title="Xác nhận lịch hẹn này?"
                onConfirm={() => handleUpdateStatus(record.id, 'CONFIRMED')}
                okText="Đồng ý"
                cancelText="Hủy"
              >
                <Button type="primary" size="small" icon={<CheckCircleOutlined />} className="confirm-action-btn">
                  Xác nhận
                </Button>
              </Popconfirm>
            )}

            {record.status === 'CONFIRMED' && (
              <>
                <Popconfirm
                  title="Check-in cho bệnh nhân?"
                  onConfirm={() => handleUpdateStatus(record.id, 'CHECKED_IN')}
                  okText="Đồng ý"
                  cancelText="Hủy"
                >
                  <Button type="primary" size="small" icon={<CheckCircleOutlined />} className="checkin-action-btn">
                    Check-in
                  </Button>
                </Popconfirm>
                
                <Popconfirm
                  title="Đánh dấu bệnh nhân vắng mặt (No Show)?"
                  onConfirm={() => handleUpdateStatus(record.id, 'NO_SHOW')}
                  okText="Đồng ý"
                  cancelText="Hủy"
                >
                  <Button type="default" danger size="small" icon={<StopOutlined />}>
                    Vắng mặt
                  </Button>
                </Popconfirm>
              </>
            )}

            {(record.status === 'PENDING' || record.status === 'CONFIRMED') && (
              <Popconfirm
                title="Hủy lịch hẹn khám này?"
                onConfirm={() => handleCancel(record.id)}
                okText="Đồng ý"
                cancelText="Không"
                okButtonProps={{ danger: true }}
              >
                <Button type="default" danger size="small" icon={<CloseCircleOutlined />}>
                  Hủy lịch
                </Button>
              </Popconfirm>
            )}

            {record.status === 'COMPLETED' && (
              <Text type="secondary" style={{ fontSize: '0.85rem' }}>Đã hoàn thành</Text>
            )}
            {record.status === 'CANCELLED' && (
              <Text type="danger" style={{ fontSize: '0.85rem' }}>Đã hủy</Text>
            )}
            {record.status === 'NO_SHOW' && (
              <Text type="warning" style={{ fontSize: '0.85rem' }}>Vắng mặt</Text>
            )}
            {record.status === 'CHECKED_IN' && (
              <Text type="success" style={{ fontSize: '0.85rem' }}>Đang chờ khám...</Text>
            )}
          </Space>
        );
      },
    },
  ];

  return (
    <div className="receptionist-appointments-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Quản lý lịch hẹn khám toàn viện</Title>
          <Text type="secondary">Xác nhận, Check-in và Điều phối bệnh nhân tới các phòng khám chuyên khoa.</Text>
        </div>
      </div>

      {/* Filters Bar */}
      <Card className="glass-panel filter-card shadow-sm" style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} sm={8} md={6}>
            <div><Text strong>Ngày khám</Text></div>
            <DatePicker 
              format="DD/MM/YYYY" 
              style={{ width: '100%', marginTop: 8 }} 
              value={filterDate}
              onChange={(date) => setFilterDate(date)}
              allowClear={false}
            />
          </Col>

          <Col xs={24} sm={8} md={8}>
            <div><Text strong>Lọc theo Bác sĩ</Text></div>
            <Select
              placeholder="Tất cả bác sĩ"
              style={{ width: '100%', marginTop: 8 }}
              allowClear
              value={selectedDoctorId}
              onChange={(value) => setSelectedDoctorId(value)}
              showSearch
              optionFilterProp="children"
            >
              {doctors.map(doc => (
                <Option key={doc.id} value={doc.id}>{doc.fullName} ({doc.specialty || 'Chuyên khoa'})</Option>
              ))}
            </Select>
          </Col>

          <Col xs={24} sm={8} md={6}>
            <div><Text strong>Trạng thái</Text></div>
            <Select
              placeholder="Tất cả trạng thái"
              style={{ width: '100%', marginTop: 8 }}
              allowClear
              value={selectedStatus}
              onChange={(value) => setSelectedStatus(value)}
            >
              <Option value="PENDING">Chờ xác nhận</Option>
              <Option value="CONFIRMED">Đã xác nhận</Option>
              <Option value="CHECKED_IN">Đã check-in</Option>
              <Option value="COMPLETED">Đã hoàn thành</Option>
              <Option value="CANCELLED">Đã hủy</Option>
              <Option value="NO_SHOW">Vắng mặt</Option>
            </Select>
          </Col>

          <Col xs={24} sm={24} md={4} style={{ display: 'flex', alignItems: 'flex-end', height: '100%' }}>
            <Button 
              type="default" 
              icon={<SearchOutlined />} 
              onClick={fetchAppointments} 
              style={{ width: '100%', height: '38px', marginTop: '28px' }}
            >
              Làm mới
            </Button>
          </Col>
        </Row>
      </Card>

      <Card className="glass-panel table-card shadow-sm">
        <Table
          columns={columns}
          dataSource={filteredData}
          rowKey="id"
          loading={loading}
          locale={{ emptyText: <Empty description="Không tìm thấy lịch hẹn nào khớp bộ lọc." /> }}
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default ReceptionistAppointments;
