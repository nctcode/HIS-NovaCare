import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, Modal, Form, DatePicker, TimePicker,
  Select, InputNumber, Space, Tag, Tooltip, Popconfirm, notification,
  Row, Col, Typography, Divider, Badge
} from 'antd';
import {
  CalendarOutlined, PlusOutlined, EditOutlined, DeleteOutlined,
  ReloadOutlined, SearchOutlined, UserOutlined, HomeOutlined,
  ClockCircleOutlined, InfoCircleOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { scheduleApi, doctorApi } from '../../../services/scheduleApi';
import { roomApi } from '../../../services/masterApi';
import DoctorSelector from '../../../components/admin/DoctorSelector/DoctorSelector';

const { Title, Text } = Typography;
const { Option } = Select;

const ScheduleManagement = () => {
  const [schedules, setSchedules] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [loading, setLoading] = useState(false);
  
  // Filters
  const [selectedDoctorId, setSelectedDoctorId] = useState(null);
  const [dateRange, setDateRange] = useState([dayjs(), dayjs().plusDays ? dayjs().plusDays(7) : dayjs().add(7, 'day')]);

  // Modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [form] = Form.useForm();

  // Load Metadata
  const loadMetadata = useCallback(async () => {
    try {
      const [docRes, roomRes] = await Promise.all([
        doctorApi.getAllDoctors(),
        roomApi.getAllActive()
      ]);
      setDoctors(Array.isArray(docRes) ? docRes : []);
      setRooms(Array.isArray(roomRes) ? roomRes : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải danh mục',
        description: 'Không thể lấy danh sách bác sĩ hoặc phòng khám.'
      });
    }
  }, []);

  useEffect(() => {
    loadMetadata();
  }, [loadMetadata]);

  // Fetch Schedules
  const fetchSchedules = useCallback(async () => {
    setLoading(true);
    try {
      let data = [];
      if (selectedDoctorId) {
        const fromDate = dateRange[0].format('YYYY-MM-DD');
        const toDate = dateRange[1].format('YYYY-MM-DD');
        data = await scheduleApi.getSchedulesByDoctorAndRange(selectedDoctorId, fromDate, toDate);
      } else {
        // If no doctor selected, we can load schedules for the start date
        const date = dateRange[0].format('YYYY-MM-DD');
        data = await scheduleApi.getSchedulesByDate(date);
      }
      setSchedules(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch làm việc',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  }, [selectedDoctorId, dateRange]);

  useEffect(() => {
    fetchSchedules();
  }, [fetchSchedules]);

  const handleSearch = () => {
    fetchSchedules();
  };

  const openCreate = () => {
    setEditingRecord(null);
    form.resetFields();
    form.setFieldsValue({
      workDate: dayjs(),
      maxPatients: 20
    });
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingRecord(record);
    form.setFieldsValue({
      doctorId: record.doctorId,
      workDate: dayjs(record.workDate),
      timeRange: [dayjs(record.startTime, 'HH:mm:ss'), dayjs(record.endTime, 'HH:mm:ss')],
      roomId: record.roomId,
      maxPatients: record.maxPatients
    });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const payload = {
        doctorId: values.doctorId,
        workDate: values.workDate.format('YYYY-MM-DD'),
        startTime: values.timeRange[0].format('HH:mm:00'),
        endTime: values.timeRange[1].format('HH:mm:00'),
        roomId: values.roomId,
        maxPatients: values.maxPatients
      };

      setLoading(true);
      if (editingRecord) {
        await scheduleApi.updateSchedule(editingRecord.id, payload);
        notification.success({ message: 'Cập nhật thành công', description: 'Đã cập nhật lịch trực.' });
      } else {
        await scheduleApi.createSchedule(payload);
        notification.success({ message: 'Tạo thành công', description: 'Đã thêm lịch trực mới.' });
      }
      setModalOpen(false);
      fetchSchedules();
    } catch (err) {
      if (err.errorFields) return;
      notification.error({
        message: 'Lỗi lưu thông tin',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      setLoading(true);
      await scheduleApi.deleteSchedule(id);
      notification.success({ message: 'Xóa thành công', description: 'Lịch trực đã bị xóa.' });
      fetchSchedules();
    } catch (err) {
      notification.error({
        message: 'Lỗi xóa lịch trực',
        description: err.response?.data?.message || 'Không thể xóa lịch này.'
      });
    } finally {
      setLoading(false);
    }
  };

  // Helper resolvers
  const getDoctorName = (id) => {
    const doc = doctors.find(d => d.profileId === id);
    return doc ? doc.fullName : `Bác sĩ #${id}`;
  };

  const getRoomName = (id) => {
    const room = rooms.find(r => r.id === id);
    return room ? `${room.name} (${room.roomNumber})` : `Phòng #${id}`;
  };

  const columns = [
    { title: '#', render: (_, __, idx) => idx + 1, width: 50, align: 'center' },
    {
      title: 'Bác sĩ',
      dataIndex: 'doctorId',
      key: 'doctor',
      render: (id) => (
        <Space>
          <UserOutlined style={{ color: 'var(--primary-color)' }} />
          <span style={{ fontWeight: '500' }}>{getDoctorName(id)}</span>
        </Space>
      )
    },
    {
      title: 'Ngày làm việc',
      dataIndex: 'workDate',
      key: 'workDate',
      render: (date) => dayjs(date).format('DD/MM/YYYY'),
      sorter: (a, b) => dayjs(a.workDate).unix() - dayjs(b.workDate).unix()
    },
    {
      title: 'Thời gian',
      key: 'time',
      render: (_, record) => (
        <Space>
          <ClockCircleOutlined />
          <span>{record.startTime.substring(0, 5)} - {record.endTime.substring(0, 5)}</span>
        </Space>
      )
    },
    {
      title: 'Phòng khám',
      dataIndex: 'roomId',
      key: 'room',
      render: (id) => (
        <Space>
          <HomeOutlined style={{ color: 'gray' }} />
          <span>{getRoomName(id)}</span>
        </Space>
      )
    },
    {
      title: 'BN tối đa',
      dataIndex: 'maxPatients',
      key: 'maxPatients',
      align: 'center',
      render: (v) => <Badge count={v} overflowCount={999} color="cyan" />
    },
    {
      title: 'Trạng thái',
      dataIndex: 'active',
      key: 'active',
      render: (active) => (
        <Tag color={active ? 'success' : 'error'}>
          {active ? 'Hoạt động' : 'Tạm ngưng (Nghỉ phép)'}
        </Tag>
      )
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 120,
      align: 'center',
      render: (_, record) => (
        <Space>
          <Tooltip title="Chỉnh sửa">
            <Button type="text" icon={<EditOutlined />} onClick={() => openEdit(record)} />
          </Tooltip>
          <Popconfirm
            title="Bạn có chắc chắn muốn xóa lịch trực này?"
            okText="Xóa"
            cancelText="Hủy"
            okType="danger"
            onConfirm={() => handleDelete(record.id)}
          >
            <Tooltip title="Xóa">
              <Button type="text" danger icon={<DeleteOutlined />} />
            </Tooltip>
          </Popconfirm>
        </Space>
      )
    }
  ];

  return (
    <div className="schedule-management-container" style={{ padding: '24px' }}>
      <Card className="glass-card" style={{ marginBottom: 24 }}>
        <Row justify="space-between" align="middle" gutter={[16, 16]}>
          <Col xs={24} md={12}>
            <Space align="center" size="middle">
              <CalendarOutlined style={{ fontSize: '32px', color: 'var(--primary-color)' }} />
              <div>
                <Title level={3} style={{ margin: 0 }}>Điều Phối Lịch Trực</Title>
                <Text type="secondary">Phân bổ, sắp xếp và quản lý lịch trực khám bệnh của bác sĩ</Text>
              </div>
            </Space>
          </Col>
          <Col xs={24} md={12} style={{ textAlign: 'right' }}>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">
              Tạo lịch trực
            </Button>
          </Col>
        </Row>
      </Card>

      <Card className="glass-card" style={{ marginBottom: 24 }}>
        <Row gutter={16} align="middle">
          <Col xs={24} sm={10} md={8}>
            <Text strong>Chọn Bác sĩ:</Text>
            <DoctorSelector
              style={{ marginTop: 8 }}
              placeholder="Tất cả bác sĩ"
              doctors={doctors}
              value={selectedDoctorId}
              onChange={(v) => setSelectedDoctorId(v)}
            />
          </Col>
          <Col xs={24} sm={10} md={10}>
            <Text strong>{selectedDoctorId ? 'Chọn khoảng ngày:' : 'Chọn ngày xem:'}</Text>
            <div style={{ marginTop: 8 }}>
              {selectedDoctorId ? (
                <DatePicker.RangePicker
                  style={{ width: '100%' }}
                  value={dateRange}
                  onChange={(dates) => setDateRange(dates)}
                  allowClear={false}
                />
              ) : (
                <DatePicker
                  style={{ width: '100%' }}
                  value={dateRange ? dateRange[0] : dayjs()}
                  onChange={(d) => setDateRange([d, d])}
                  allowClear={false}
                />
              )}
            </div>
          </Col>
          <Col xs={24} sm={4} md={6} style={{ marginTop: 24 }}>
            <Space>
              <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
                Tìm kiếm
              </Button>
              <Button icon={<ReloadOutlined />} onClick={() => {
                setSelectedDoctorId(null);
                setDateRange([dayjs(), dayjs().add(7, 'day')]);
              }} />
            </Space>
          </Col>
        </Row>
      </Card>

      <Card className="glass-card" bodyStyle={{ padding: 0 }}>
        <div style={{ padding: '12px 24px', display: 'flex', alignItems: 'center' }}>
          <InfoCircleOutlined style={{ marginRight: 8, color: 'var(--primary-color)' }} />
          <Text type="secondary">
            {selectedDoctorId 
              ? `Hiển thị lịch trực của bác sĩ từ ngày ${dateRange[0].format('DD/MM/YYYY')} đến ngày ${dateRange[1].format('DD/MM/YYYY')}`
              : `Hiển thị tất cả lịch trực ngày ${dateRange ? dateRange[0].format('DD/MM/YYYY') : dayjs().format('DD/MM/YYYY')}`}
          </Text>
        </div>
        <Divider style={{ margin: 0 }} />
        <Table
          columns={columns}
          dataSource={schedules}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true }}
        />
      </Card>

      <Modal
        title={editingRecord ? 'Cập nhật lịch trực' : 'Thêm lịch trực mới'}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText={editingRecord ? 'Cập nhật' : 'Tạo mới'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={500}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item
            name="doctorId"
            label="Bác sĩ điều trị"
            rules={[{ required: true, message: 'Vui lòng chọn bác sĩ!' }]}
          >
            <DoctorSelector placeholder="Chọn bác sĩ trực" disabled={editingRecord !== null} doctors={doctors} />
          </Form.Item>

          <Form.Item
            name="workDate"
            label="Ngày làm việc"
            rules={[{ required: true, message: 'Vui lòng chọn ngày làm việc!' }]}
          >
            <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
          </Form.Item>

          <Form.Item
            name="timeRange"
            label="Thời gian trực"
            rules={[{ required: true, message: 'Vui lòng chọn thời gian trực!' }]}
          >
            <TimePicker.RangePicker
              format="HH:mm"
              minuteStep={30}
              style={{ width: '100%' }}
              placeholder={['Giờ bắt đầu', 'Giờ kết thúc']}
            />
          </Form.Item>

          <Form.Item
            name="roomId"
            label="Phòng khám"
            rules={[{ required: true, message: 'Vui lòng chọn phòng!' }]}
          >
            <Select placeholder="Chọn phòng khám bệnh trực">
              {rooms.map(room => (
                <Option key={room.id} value={room.id}>
                  {room.name} (Phòng {room.roomNumber})
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="maxPatients"
            label="Số lượng bệnh nhân tối đa tiếp nhận"
            rules={[{ required: true, message: 'Vui lòng nhập số bệnh nhân!' }]}
          >
            <InputNumber min={1} max={100} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ScheduleManagement;
