import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, Modal, Form, DatePicker, Select, Input,
  Space, Tag, Popconfirm, notification, Row, Col, Typography,
  Divider, Tooltip
} from 'antd';
import {
  FileTextOutlined, PlusOutlined, DeleteOutlined, UserOutlined,
  CalendarOutlined, SearchOutlined, ReloadOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { leaveApi, doctorApi } from '../../../services/scheduleApi';
import DoctorSelector from '../../../components/admin/DoctorSelector/DoctorSelector';

const { Title, Text } = Typography;
const { Option } = Select;

const LeaveManagement = () => {
  const [leaves, setLeaves] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  
  // Filters
  const [selectedDoctorId, setSelectedDoctorId] = useState(null);
  
  const [form] = Form.useForm();

  // Load Metadata
  const loadMetadata = useCallback(async () => {
    try {
      const docRes = await doctorApi.getAllDoctors();
      setDoctors(Array.isArray(docRes) ? docRes : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải danh mục',
        description: 'Không thể lấy danh sách bác sĩ.'
      });
    }
  }, []);

  useEffect(() => {
    loadMetadata();
  }, [loadMetadata]);

  // Fetch Leaves
  const fetchLeaves = useCallback(async () => {
    setLoading(true);
    try {
      let data = [];
      if (selectedDoctorId) {
        // Query leaves for specific doctor for a large range
        const fromDate = dayjs().subtract(30, 'day').format('YYYY-MM-DD');
        const toDate = dayjs().add(90, 'day').format('YYYY-MM-DD');
        data = await leaveApi.getLeavesByDoctorAndRange(selectedDoctorId, fromDate, toDate);
      } else {
        data = await leaveApi.getAll();
      }
      setLeaves(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải danh sách nghỉ phép',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  }, [selectedDoctorId]);

  useEffect(() => {
    fetchLeaves();
  }, [fetchLeaves]);

  const openCreate = () => {
    form.resetFields();
    form.setFieldsValue({ leaveDate: dayjs() });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      const payload = {
        doctorId: values.doctorId,
        leaveDate: values.leaveDate.format('YYYY-MM-DD'),
        reason: values.reason
      };

      setLoading(true);
      await leaveApi.createLeave(payload);
      notification.success({
        message: 'Tạo thành công',
        description: 'Lịch nghỉ phép đã được đăng ký và các lịch trực trong ngày đã tạm ngưng.'
      });
      setModalOpen(false);
      fetchLeaves();
    } catch (err) {
      if (err.errorFields) return;
      notification.error({
        message: 'Lỗi lưu nghỉ phép',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    try {
      setLoading(true);
      await leaveApi.deleteLeave(id);
      notification.success({
        message: 'Xóa thành công',
        description: 'Lịch nghỉ phép đã được xóa và các lịch trực tương ứng đã hoạt động lại.'
      });
      fetchLeaves();
    } catch (err) {
      notification.error({
        message: 'Lỗi hủy nghỉ phép',
        description: err.response?.data?.message || 'Không thể hủy nghỉ phép.'
      });
    } finally {
      setLoading(false);
    }
  };

  // Resolvers
  const getDoctorName = (id) => {
    const doc = doctors.find(d => d.profileId === id);
    return doc ? doc.fullName : `Bác sĩ #${id}`;
  };

  const columns = [
    { title: '#', render: (_, __, idx) => idx + 1, width: 50, align: 'center' },
    {
      title: 'Bác sĩ nghỉ',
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
      title: 'Ngày nghỉ phép',
      dataIndex: 'leaveDate',
      key: 'leaveDate',
      render: (date) => (
        <span style={{ fontWeight: '500' }}>
          {dayjs(date).format('dddd, DD/MM/YYYY')}
        </span>
      ),
      sorter: (a, b) => dayjs(a.leaveDate).unix() - dayjs(b.leaveDate).unix()
    },
    {
      title: 'Lý do nghỉ phép',
      dataIndex: 'reason',
      key: 'reason',
      ellipsis: true,
      render: (v) => v || <Text type="secondary">Chưa cập nhật lý do</Text>
    },
    {
      title: 'Tạo bởi / Lúc',
      key: 'audit',
      render: (_, record) => (
        <div>
          <div><Tag color="purple">{record.createdBy || 'system'}</Tag></div>
          <small style={{ color: 'gray' }}>
            {record.createdAt ? dayjs(record.createdAt).format('DD/MM/YYYY HH:mm') : 'N/A'}
          </small>
        </div>
      )
    },
    {
      title: 'Thao tác',
      key: 'actions',
      width: 120,
      align: 'center',
      render: (_, record) => (
        <Popconfirm
          title="Hủy đăng ký nghỉ phép này?"
          description="Lịch trực trong ngày sẽ hoạt động trở lại bình thường."
          okText="Đồng ý"
          cancelText="Hủy"
          okType="danger"
          onConfirm={() => handleDelete(record.id)}
        >
          <Button type="link" danger>Hủy nghỉ phép</Button>
        </Popconfirm>
      )
    }
  ];

  return (
    <div className="leave-management-container" style={{ padding: '24px' }}>
      <Card className="glass-card" style={{ marginBottom: 24 }}>
        <Row justify="space-between" align="middle" gutter={[16, 16]}>
          <Col xs={24} md={12}>
            <Space align="center" size="middle">
              <FileTextOutlined style={{ fontSize: '32px', color: 'red' }} />
              <div>
                <Title level={3} style={{ margin: 0 }}>Quản Lý Báo Nghỉ Phép</Title>
                <Text type="secondary">Theo dõi, đăng ký và quản lý các lịch xin nghỉ của bác sĩ lâm sàng</Text>
              </div>
            </Space>
          </Col>
          <Col xs={24} md={12} style={{ textAlign: 'right' }}>
            <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">
              Đăng ký nghỉ phép
            </Button>
          </Col>
        </Row>
      </Card>

      <Card className="glass-card" style={{ marginBottom: 24 }}>
        <Row gutter={16} align="middle">
          <Col xs={24} sm={16} md={12}>
            <Text strong>Lọc theo Bác sĩ:</Text>
            <DoctorSelector
              style={{ marginTop: 8 }}
              placeholder="Hiển thị tất cả bác sĩ"
              doctors={doctors}
              value={selectedDoctorId}
              onChange={(v) => setSelectedDoctorId(v)}
            />
          </Col>
          <Col xs={24} sm={8} md={6} style={{ marginTop: 24 }}>
            <Space>
              <Button type="primary" icon={<SearchOutlined />} onClick={fetchLeaves}>
                Lọc dữ liệu
              </Button>
              <Button icon={<ReloadOutlined />} onClick={() => setSelectedDoctorId(null)} />
            </Space>
          </Col>
        </Row>
      </Card>

      <Card className="glass-card" bodyStyle={{ padding: 0 }}>
        <Table
          columns={columns}
          dataSource={leaves}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true }}
        />
      </Card>

      <Modal
        title="Đăng ký nghỉ phép cho Bác sĩ"
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText="Đăng ký nghỉ"
        cancelText="Hủy"
        confirmLoading={loading}
        width={480}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item
            name="doctorId"
            label="Bác sĩ đăng ký nghỉ"
            rules={[{ required: true, message: 'Vui lòng chọn bác sĩ!' }]}
          >
            <DoctorSelector placeholder="Chọn bác sĩ xin nghỉ" doctors={doctors} />
          </Form.Item>

          <Form.Item
            name="leaveDate"
            label="Ngày xin nghỉ"
            rules={[{ required: true, message: 'Vui lòng chọn ngày nghỉ!' }]}
          >
            <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
          </Form.Item>

          <Form.Item
            name="reason"
            label="Lý do nghỉ phép"
            rules={[{ required: true, message: 'Vui lòng nhập lý do!' }]}
          >
            <Input.TextArea rows={4} placeholder="Nhập lý do nghỉ phép của bác sĩ..." />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default LeaveManagement;
