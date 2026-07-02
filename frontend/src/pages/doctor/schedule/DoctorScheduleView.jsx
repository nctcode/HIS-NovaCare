import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Col, Row, DatePicker, Button, Modal, Form, TimePicker,
  Select, InputNumber, Table, Tag, Space, Tooltip, Popconfirm,
  notification, Typography, Divider, Tabs
} from 'antd';
import {
  CalendarOutlined, PlusOutlined, DeleteOutlined, FormOutlined,
  ClockCircleOutlined, HomeOutlined, UserOutlined, FileTextOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import weekOfYear from 'dayjs/plugin/weekOfYear';
import customParseFormat from 'dayjs/plugin/customParseFormat';
import { useAuth } from '../../../context/AuthContext';
import { scheduleApi, leaveApi } from '../../../services/scheduleApi';
import { roomApi } from '../../../services/masterApi';
import LeaveRequestForm from '../../../components/doctor/LeaveRequestForm/LeaveRequestForm';

dayjs.extend(weekOfYear);
dayjs.extend(customParseFormat);

const { Title, Text } = Typography;
const { Option } = Select;

const DoctorScheduleView = () => {
  const { user } = useAuth();
  const [currentWeek, setCurrentWeek] = useState(dayjs());
  const [schedules, setSchedules] = useState([]);
  const [leaves, setLeaves] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [loading, setLoading] = useState(false);
  
  // Modals state
  const [scheduleModalOpen, setScheduleModalOpen] = useState(false);
  const [leaveModalOpen, setLeaveModalOpen] = useState(false);
  const [editingSchedule, setEditingSchedule] = useState(null);
  
  const [scheduleForm] = Form.useForm();
  const [leaveForm] = Form.useForm();

  const doctorId = user?.profileId;

  // Load Rooms
  useEffect(() => {
    const fetchRooms = async () => {
      try {
        const res = await roomApi.getAllActive();
        setRooms(Array.isArray(res) ? res : []);
      } catch (err) {
        console.error('Lỗi tải danh sách phòng:', err);
      }
    };
    fetchRooms();
  }, []);

  const fetchData = useCallback(async () => {
    if (!doctorId) return;
    setLoading(true);
    try {
      const startOfWeek = currentWeek.startOf('week').format('YYYY-MM-DD');
      const endOfWeek = currentWeek.endOf('week').format('YYYY-MM-DD');
      
      const [scheduleData, leaveData] = await Promise.all([
        scheduleApi.getSchedulesByDoctorAndRange(doctorId, startOfWeek, endOfWeek),
        leaveApi.getLeavesByDoctorAndRange(doctorId, startOfWeek, endOfWeek)
      ]);
      
      setSchedules(Array.isArray(scheduleData) ? scheduleData : []);
      setLeaves(Array.isArray(leaveData) ? leaveData : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải dữ liệu',
        description: err.response?.data?.message || 'Không thể lấy dữ liệu lịch làm việc.'
      });
    } finally {
      setLoading(false);
    }
  }, [doctorId, currentWeek]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleWeekChange = (date) => {
    if (date) {
      setCurrentWeek(date);
    }
  };

  const openCreateSchedule = () => {
    setEditingSchedule(null);
    scheduleForm.resetFields();
    scheduleForm.setFieldsValue({
      workDate: dayjs(),
      maxPatients: 20
    });
    setScheduleModalOpen(true);
  };

  const openEditSchedule = (record) => {
    setEditingSchedule(record);
    scheduleForm.setFieldsValue({
      workDate: dayjs(record.workDate),
      timeRange: [dayjs(record.startTime, 'HH:mm:ss'), dayjs(record.endTime, 'HH:mm:ss')],
      roomId: record.roomId,
      maxPatients: record.maxPatients
    });
    setScheduleModalOpen(true);
  };

  const handleScheduleSubmit = async () => {
    try {
      const values = await scheduleForm.validateFields();
      const payload = {
        doctorId,
        workDate: values.workDate.format('YYYY-MM-DD'),
        startTime: values.timeRange[0].format('HH:mm:00'),
        endTime: values.timeRange[1].format('HH:mm:00'),
        roomId: values.roomId,
        maxPatients: values.maxPatients
      };

      setLoading(true);
      if (editingSchedule) {
        await scheduleApi.updateSchedule(editingSchedule.id, payload);
        notification.success({ message: 'Thành công', description: 'Cập nhật lịch làm việc thành công!' });
      } else {
        await scheduleApi.createSchedule(payload);
        notification.success({ message: 'Thành công', description: 'Đăng ký lịch làm việc thành công!' });
      }
      setScheduleModalOpen(false);
      fetchData();
    } catch (err) {
      if (err.errorFields) return;
      notification.error({
        message: 'Lỗi lưu lịch làm việc',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteSchedule = async (id) => {
    try {
      setLoading(true);
      await scheduleApi.deleteSchedule(id);
      notification.success({ message: 'Thành công', description: 'Đã xóa lịch làm việc.' });
      fetchData();
    } catch (err) {
      notification.error({
        message: 'Lỗi xóa lịch làm việc',
        description: err.response?.data?.message || 'Không thể xóa lịch làm việc.'
      });
    } finally {
      setLoading(false);
    }
  };

  const handleLeaveSubmit = async () => {
    try {
      const values = await leaveForm.validateFields();
      const payload = {
        doctorId,
        leaveDate: values.leaveDate.format('YYYY-MM-DD'),
        reason: values.reason
      };

      setLoading(true);
      await leaveApi.createLeave(payload);
      notification.success({
        message: 'Thành công',
        description: 'Đăng ký nghỉ phép thành công. Các lịch làm việc cùng ngày đã tự động tạm ngưng.'
      });
      setLeaveModalOpen(false);
      fetchData();
    } catch (err) {
      if (err.errorFields) return;
      notification.error({
        message: 'Lỗi đăng ký nghỉ phép',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDeleteLeave = async (id) => {
    try {
      setLoading(true);
      await leaveApi.deleteLeave(id);
      notification.success({
        message: 'Thành công',
        description: 'Đã hủy nghỉ phép. Lịch làm việc trong ngày đã tự động hoạt động lại.'
      });
      fetchData();
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy nghỉ phép',
        description: err.response?.data?.message || 'Không thể hủy nghỉ phép.'
      });
    } finally {
      setLoading(false);
    }
  };

  // Helper to resolve Room Name
  const getRoomName = (roomId) => {
    const room = rooms.find(r => r.id === roomId);
    return room ? `${room.name} (${room.roomNumber})` : `Phòng #${roomId}`;
  };

  // Columns for Schedules table
  const scheduleColumns = [
    {
      title: 'Ngày làm việc',
      dataIndex: 'workDate',
      key: 'workDate',
      render: (date) => (
        <span style={{ fontWeight: '500' }}>
          {dayjs(date).format('dddd, DD/MM/YYYY')}
        </span>
      ),
      sorter: (a, b) => dayjs(a.workDate).unix() - dayjs(b.workDate).unix()
    },
    {
      title: 'Thời gian',
      key: 'time',
      render: (_, record) => (
        <Space>
          <ClockCircleOutlined style={{ color: 'var(--primary-color)' }} />
          <span>{record.startTime.substring(0, 5)} - {record.endTime.substring(0, 5)}</span>
        </Space>
      )
    },
    {
      title: 'Phòng khám',
      dataIndex: 'roomId',
      key: 'roomId',
      render: (roomId) => (
        <Space>
          <HomeOutlined style={{ color: 'gray' }} />
          <span>{getRoomName(roomId)}</span>
        </Space>
      )
    },
    {
      title: 'Số BN tối đa',
      dataIndex: 'maxPatients',
      key: 'maxPatients',
      align: 'center',
      render: (val) => <Tag color="blue">{val} bệnh nhân</Tag>
    },
    {
      title: 'Trạng thái',
      dataIndex: 'active',
      key: 'active',
      render: (active) => (
        <Tag color={active ? 'success' : 'error'}>
          {active ? 'Đang hoạt động' : 'Tạm ngưng (Nghỉ phép)'}
        </Tag>
      )
    },
    {
      title: 'Thao tác',
      key: 'actions',
      align: 'center',
      width: 120,
      render: (_, record) => (
        <Space>
          <Tooltip title="Chỉnh sửa">
            <Button
              type="text"
              icon={<FormOutlined />}
              onClick={() => openEditSchedule(record)}
              disabled={!record.active}
            />
          </Tooltip>
          <Popconfirm
            title="Xóa lịch làm việc này?"
            okText="Xóa"
            cancelText="Hủy"
            okType="danger"
            onConfirm={() => handleDeleteSchedule(record.id)}
          >
            <Tooltip title="Xóa">
              <Button type="text" danger icon={<DeleteOutlined />} />
            </Tooltip>
          </Popconfirm>
        </Space>
      )
    }
  ];

  // Columns for Leaves table
  const leaveColumns = [
    {
      title: 'Ngày nghỉ',
      dataIndex: 'leaveDate',
      key: 'leaveDate',
      render: (date) => (
        <span style={{ fontWeight: '500' }}>
          {dayjs(date).format('dddd, DD/MM/YYYY')}
        </span>
      )
    },
    {
      title: 'Lý do nghỉ',
      dataIndex: 'reason',
      key: 'reason',
      ellipsis: true,
      render: (val) => val || <Text type="secondary">Không có lý do</Text>
    },
    {
      title: 'Người tạo',
      dataIndex: 'createdBy',
      key: 'createdBy',
      render: (val) => <Tag icon={<UserOutlined />}>{val}</Tag>
    },
    {
      title: 'Thao tác',
      key: 'actions',
      align: 'center',
      width: 100,
      render: (_, record) => (
        <Popconfirm
          title="Hủy đăng ký nghỉ phép này?"
          description="Lịch làm việc trong ngày sẽ được kích hoạt lại."
          okText="Đồng ý"
          cancelText="Hủy"
          okType="danger"
          onConfirm={() => handleDeleteLeave(record.id)}
        >
          <Button type="link" danger>Hủy nghỉ</Button>
        </Popconfirm>
      )
    }
  ];

  return (
    <div className="schedule-view-container" style={{ padding: '24px' }}>
      <Card className="glass-card" style={{ marginBottom: '24px' }}>
        <Row justify="space-between" align="middle" gutter={[16, 16]}>
          <Col xs={24} md={12}>
            <Space align="center" size="middle">
              <CalendarOutlined style={{ fontSize: '32px', color: 'var(--primary-color)' }} />
              <div>
                <Title level={3} style={{ margin: 0 }}>Lịch Trực & Nghỉ Phép</Title>
                <Text type="secondary">Quản lý và đăng ký lịch làm việc hàng tuần, báo nghỉ phép</Text>
              </div>
            </Space>
          </Col>
          <Col xs={24} md={12} style={{ textAlign: 'right' }}>
            <Space wrap>
              <DatePicker
                picker="week"
                value={currentWeek}
                onChange={handleWeekChange}
                format="Tuần ww - YYYY"
                allowClear={false}
              />
              <Button
                type="primary"
                icon={<PlusOutlined />}
                onClick={openCreateSchedule}
              >
                Đăng ký lịch trực
              </Button>
              <Button
                danger
                icon={<CalendarOutlined />}
                onClick={() => {
                  leaveForm.resetFields();
                  leaveForm.setFieldsValue({ leaveDate: dayjs() });
                  setLeaveModalOpen(true);
                }}
              >
                Đăng ký nghỉ phép
              </Button>
            </Space>
          </Col>
        </Row>
      </Card>

      <Tabs defaultActiveKey="schedules">
        <Tabs.TabPane
          tab={
            <span>
              <ClockCircleOutlined /> Lịch làm việc tuần này
            </span>
          }
          key="schedules"
        >
          <Card className="glass-card" bodyStyle={{ padding: 0 }}>
            <Table
              columns={scheduleColumns}
              dataSource={schedules}
              rowKey="id"
              loading={loading}
              pagination={false}
              locale={{ emptyText: 'Chưa đăng ký lịch làm việc nào cho tuần này.' }}
            />
          </Card>
        </Tabs.TabPane>
        
        <Tabs.TabPane
          tab={
            <span>
              <FileTextOutlined /> Lịch sử nghỉ phép
            </span>
          }
          key="leaves"
        >
          <Card className="glass-card" bodyStyle={{ padding: 0 }}>
            <Table
              columns={leaveColumns}
              dataSource={leaves}
              rowKey="id"
              loading={loading}
              pagination={false}
              locale={{ emptyText: 'Không có lịch nghỉ phép nào trong tuần này.' }}
            />
          </Card>
        </Tabs.TabPane>
      </Tabs>

      {/* Schedule Modal */}
      <Modal
        title={editingSchedule ? 'Cập nhật lịch làm việc' : 'Đăng ký lịch làm việc mới'}
        open={scheduleModalOpen}
        onOk={handleScheduleSubmit}
        onCancel={() => setScheduleModalOpen(false)}
        okText={editingSchedule ? 'Cập nhật' : 'Đăng ký'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={480}
        destroyOnClose
      >
        <Form form={scheduleForm} layout="vertical" style={{ marginTop: 16 }}>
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
            label="Phòng làm việc / Khám bệnh"
            rules={[{ required: true, message: 'Vui lòng chọn phòng!' }]}
          >
            <Select placeholder="Chọn phòng trực" allowClear>
              {rooms.map(room => (
                <Option key={room.id} value={room.id}>
                  {room.name} (Phòng {room.roomNumber})
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="maxPatients"
            label="Số lượng bệnh nhân tiếp nhận tối đa"
            rules={[{ required: true, message: 'Vui lòng nhập số bệnh nhân tối đa!' }]}
          >
            <InputNumber min={1} max={100} style={{ width: '100%' }} />
          </Form.Item>
        </Form>
      </Modal>

      {/* Leave Modal */}
      <Modal
        title="Đăng ký nghỉ phép"
        open={leaveModalOpen}
        onOk={handleLeaveSubmit}
        onCancel={() => setLeaveModalOpen(false)}
        okText="Đăng ký nghỉ"
        cancelText="Hủy"
        confirmLoading={loading}
        width={480}
        destroyOnClose
      >
        <LeaveRequestForm form={leaveForm} />
      </Modal>
    </div>
  );
};

export default DoctorScheduleView;
