import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, Modal, Form, DatePicker, Select, Input,
  Space, Tag, Popconfirm, notification, Row, Col, Typography, Empty, Spin
} from 'antd';
import {
  CalendarOutlined, PlusOutlined, DeleteOutlined, InfoCircleOutlined,
  ClockCircleOutlined, UserOutlined, FileTextOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { appointmentApi } from '../../../services/appointmentApi';
import { scheduleApi, doctorApi } from '../../../services/scheduleApi';
import './PatientAppointments.css';

const { Title, Text } = Typography;
const { Option } = Select;

const PatientAppointments = () => {
  const { user } = useAuth();
  const patientId = user?.profileId;

  const [appointments, setAppointments] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [availableSlots, setAvailableSlots] = useState([]);
  const [loading, setLoading] = useState(false);
  const [bookingLoading, setBookingLoading] = useState(false);
  const [slotsLoading, setSlotsLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);

  const [form] = Form.useForm();
  
  // Selected fields in form for slot checking
  const formDoctorId = Form.useWatch('doctorId', form);
  const formDate = Form.useWatch('appointmentDate', form);

  // Fetch appointments list
  const fetchAppointments = useCallback(async () => {
    if (!patientId) return;
    setLoading(true);
    try {
      const data = await appointmentApi.getPatientAppointments(patientId);
      setAppointments(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch hẹn',
        description: 'Không thể kết nối danh sách lịch hẹn của bạn.'
      });
    } finally {
      setLoading(false);
    }
  }, [patientId]);

  // Load doctors metadata
  const fetchDoctors = useCallback(async () => {
    try {
      const data = await doctorApi.getAllDoctors();
      setDoctors(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Failed to load doctors', err);
    }
  }, []);

  useEffect(() => {
    fetchAppointments();
    fetchDoctors();
  }, [fetchAppointments, fetchDoctors]);

  // Fetch available slots when doctor or date changes in the booking form
  useEffect(() => {
    const fetchSlots = async () => {
      if (!formDoctorId || !formDate) {
        setAvailableSlots([]);
        return;
      }
      setSlotsLoading(true);
      try {
        const formattedDate = formDate.format('YYYY-MM-DD');
        const slots = await scheduleApi.getAvailableSlots(formDoctorId, formattedDate);
        // Only show slots that are active, available and have remaining capacity
        const filtered = Array.isArray(slots)
          ? slots.filter(s => s.available && s.remaining > 0)
          : [];
        setAvailableSlots(filtered);
      } catch (err) {
        notification.error({
          message: 'Lỗi tải ca khám',
          description: 'Không thể lấy khung giờ trống của bác sĩ.'
        });
        setAvailableSlots([]);
      } finally {
        setSlotsLoading(false);
      }
    };
    fetchSlots();
  }, [formDoctorId, formDate]);

  // Cancel Appointment
  const handleCancel = async (id) => {
    try {
      await appointmentApi.cancelAppointment(id);
      notification.success({
        message: 'Hủy lịch thành công',
        description: 'Lịch hẹn của bạn đã được hủy.'
      });
      fetchAppointments();
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy lịch',
        description: err.response?.data?.message || 'Có lỗi xảy ra khi hủy lịch.'
      });
    }
  };

  // Create Appointment
  const handleBookingSubmit = async (values) => {
    setBookingLoading(true);
    try {
      const requestData = {
        patientId: patientId,
        doctorId: values.doctorId,
        appointmentDate: values.appointmentDate.format('YYYY-MM-DD'),
        slotTime: values.slotTime + ':00', // Format to HH:mm:ss for backend
        reason: values.reason
      };

      await appointmentApi.createAppointment(requestData);
      
      notification.success({
        message: 'Đặt lịch thành công',
        description: 'Lịch khám của bạn đang được chờ xác nhận.'
      });
      setModalOpen(false);
      form.resetFields();
      fetchAppointments();
    } catch (err) {
      notification.error({
        message: 'Đặt lịch thất bại',
        description: err.response?.data?.message || 'Khung giờ này có thể vừa bị trùng hoặc lỗi hệ thống.'
      });
    } finally {
      setBookingLoading(false);
    }
  };

  // Status Column Renderer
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
      title: 'Bác sĩ',
      dataIndex: 'doctorName',
      key: 'doctorName',
      render: (name, record) => (
        <Space>
          <Avatar icon={<UserOutlined />} className="doctor-avatar-small" />
          <div>
            <div><Text strong>{name}</Text></div>
            <Text type="secondary" style={{ fontSize: '0.8rem' }}>{record.specialty || 'Chuyên khoa'}</Text>
          </div>
        </Space>
      ),
    },
    {
      title: 'Ngày khám',
      dataIndex: 'appointmentDate',
      key: 'appointmentDate',
      render: (date) => <Text><CalendarOutlined /> {dayjs(date).format('DD/MM/YYYY')}</Text>,
    },
    {
      title: 'Giờ khám',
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
        const canCancel = record.status === 'PENDING' || record.status === 'CONFIRMED';
        return canCancel ? (
          <Popconfirm
            title="Bạn có chắc chắn muốn hủy lịch hẹn này?"
            onConfirm={() => handleCancel(record.id)}
            okText="Đồng ý"
            cancelText="Hủy bỏ"
            okButtonProps={{ danger: true }}
          >
            <Button type="link" danger icon={<DeleteOutlined />}>
              Hủy lịch
            </Button>
          </Popconfirm>
        ) : (
          <Text type="secondary">-</Text>
        );
      },
    },
  ];

  return (
    <div className="patient-appointments-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Lịch hẹn của tôi</Title>
          <Text type="secondary">Quản lý và đặt lịch khám bệnh trực tuyến của bạn tại NovaCare HIS.</Text>
        </div>
        <Button 
          type="primary" 
          icon={<PlusOutlined />} 
          size="large" 
          onClick={() => setModalOpen(true)}
          className="book-btn"
        >
          Đặt lịch khám mới
        </Button>
      </div>

      <Card className="glass-panel table-card shadow-sm">
        <Table
          columns={columns}
          dataSource={appointments}
          rowKey="id"
          loading={loading}
          locale={{ emptyText: <Empty description="Bạn chưa có lịch hẹn nào." /> }}
          pagination={{ pageSize: 8 }}
        />
      </Card>

      {/* Booking Modal */}
      <Modal
        title={
          <div className="modal-header-title">
            <CalendarOutlined /> <span>Đăng Ký Đặt Lịch Hẹn Khám</span>
          </div>
        }
        open={modalOpen}
        onCancel={() => {
          setModalOpen(false);
          form.resetFields();
        }}
        footer={null}
        width={550}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleBookingSubmit}
          initialValues={{ appointmentDate: dayjs().add(1, 'day') }}
          className="booking-form"
        >
          <Row gutter={16}>
            <Col span={24}>
              <Form.Item
                name="doctorId"
                label="Chọn Bác sĩ chuyên khoa"
                rules={[{ required: true, message: 'Vui lòng chọn bác sĩ khám' }]}
              >
                <Select placeholder="Chọn bác sĩ..." showSearch optionFilterProp="children">
                  {doctors.map(doc => (
                    <Option key={doc.id} value={doc.id}>
                      {doc.fullName} ({doc.specialty || 'Chuyên khoa'})
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="appointmentDate"
                label="Ngày muốn khám"
                rules={[{ required: true, message: 'Vui lòng chọn ngày khám' }]}
              >
                <DatePicker
                  format="DD/MM/YYYY"
                  style={{ width: '100%' }}
                  disabledDate={(current) => 
                    current && (current < dayjs().startOf('day') || current > dayjs().add(30, 'day'))
                  }
                />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="slotTime"
                label="Khung giờ trống"
                rules={[{ required: true, message: 'Vui lòng chọn giờ khám' }]}
              >
                <Select 
                  placeholder={slotsLoading ? "Đang tải ca..." : "Chọn giờ khám..."}
                  disabled={!formDoctorId || !formDate || slotsLoading}
                  loading={slotsLoading}
                >
                  {availableSlots.map(slot => {
                    const timeStr = slot.startTime.substring(0, 5);
                    return (
                      <Option key={slot.startTime} value={slot.startTime}>
                        {timeStr} (Còn {slot.remaining} chỗ)
                      </Option>
                    );
                  })}
                </Select>
              </Form.Item>
            </Col>

            <Col span={24}>
              <Form.Item
                name="reason"
                label="Triệu chứng / Lý do khám"
                rules={[{ required: true, message: 'Vui lòng nhập lý do hoặc triệu chứng khám' }]}
              >
                <Input.TextArea 
                  rows={3} 
                  placeholder="Ghi nhận triệu chứng lâm sàng sơ bộ..." 
                  maxLength={500}
                  showCount
                />
              </Form.Item>
            </Col>
          </Row>

          <div className="form-info-box">
            <InfoCircleOutlined />
            <Text type="secondary" style={{ fontSize: '0.85rem', marginLeft: '6px' }}>
              Lịch khám trực tuyến sẽ được gửi tới lễ tân xử lý và xác nhận lại với bạn qua số điện thoại/email đăng ký.
            </Text>
          </div>

          <div className="form-actions">
            <Button onClick={() => setModalOpen(false)} style={{ marginRight: 8 }}>
              Hủy bỏ
            </Button>
            <Button type="primary" htmlType="submit" loading={bookingLoading} className="confirm-booking-btn">
              Xác nhận Đặt Lịch
            </Button>
          </div>
        </Form>
      </Modal>
    </div>
  );
};

export default PatientAppointments;
