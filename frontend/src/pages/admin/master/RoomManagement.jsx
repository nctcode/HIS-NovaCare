import React, { useState, useEffect, useCallback } from 'react';
import {
  Table, Button, Modal, Form, Input, Select, Switch, Space,
  Tooltip, notification, Popconfirm, Tag, Typography, Row, Col, Card
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined,
  ReloadOutlined, HomeOutlined
} from '@ant-design/icons';
import { roomApi, departmentApi } from '../../../services/masterApi';
import './MasterManagement.css';

const { Title, Text } = Typography;
const { Option } = Select;

const RoomManagement = () => {
  const [data, setData] = useState([]);
  const [departments, setDepartments] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [form] = Form.useForm();

  const fetchData = useCallback(async (query = '') => {
    setLoading(true);
    try {
      const result = await roomApi.getAll(query);
      setData(Array.isArray(result) ? result : []);
    } catch (err) {
      notification.error({ message: 'Lỗi tải dữ liệu', description: err.response?.data?.message || 'Không thể kết nối đến server.' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchData();
    departmentApi.getAllActive().then(r => setDepartments(Array.isArray(r) ? r : [])).catch(() => {});
  }, [fetchData]);

  const openCreate = () => {
    setEditingRecord(null);
    form.resetFields();
    form.setFieldsValue({ active: true });
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingRecord(record);
    form.setFieldsValue({
      roomCode: record.roomCode,
      roomName: record.roomName,
      departmentId: record.department?.id,
      floor: record.floor,
      active: record.active,
    });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      const payload = {
        roomCode: values.roomCode,
        roomName: values.roomName,
        floor: values.floor,
        active: values.active,
        department: values.departmentId ? { id: values.departmentId } : null,
      };
      if (editingRecord) {
        await roomApi.update(editingRecord.id, payload);
        notification.success({ message: 'Cập nhật thành công', description: `Phòng "${values.roomName}" đã được cập nhật.` });
      } else {
        await roomApi.create(payload);
        notification.success({ message: 'Tạo thành công', description: `Phòng "${values.roomName}" đã được tạo.` });
      }
      setModalOpen(false);
      fetchData(searchQuery);
    } catch (err) {
      if (err.errorFields) return;
      notification.error({ message: 'Lỗi', description: err.response?.data?.message || 'Có lỗi xảy ra.' });
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id, name) => {
    try {
      await roomApi.delete(id);
      notification.success({ message: 'Đã xóa', description: `Phòng "${name}" đã được xóa.` });
      fetchData(searchQuery);
    } catch (err) {
      notification.error({ message: 'Lỗi xóa', description: err.response?.data?.message || 'Không thể xóa phòng này.' });
    }
  };

  const handleSearch = (e) => {
    const q = e.target.value;
    setSearchQuery(q);
    fetchData(q);
  };

  const columns = [
    { title: 'Mã phòng', dataIndex: 'roomCode', key: 'roomCode', width: 120, render: (v) => <Tag color="geekblue">{v}</Tag> },
    { title: 'Tên phòng', dataIndex: 'roomName', key: 'roomName', ellipsis: true },
    { title: 'Khoa phụ trách', dataIndex: ['department', 'name'], key: 'department', render: (v) => v ? <Tag color="purple">{v}</Tag> : <Text type="secondary">—</Text> },
    { title: 'Tầng', dataIndex: 'floor', key: 'floor', width: 100, render: (v) => v || <Text type="secondary">—</Text> },
    {
      title: 'Trạng thái', dataIndex: 'active', key: 'active', width: 120, align: 'center',
      render: (v) => <Tag color={v ? 'success' : 'default'}>{v ? 'Hoạt động' : 'Ngừng'}</Tag>
    },
    {
      title: 'Thao tác', key: 'actions', width: 120, align: 'center',
      render: (_, record) => (
        <Space>
          <Tooltip title="Chỉnh sửa">
            <Button type="text" icon={<EditOutlined />} onClick={() => openEdit(record)} className="btn-edit" />
          </Tooltip>
          <Popconfirm title={`Xóa phòng "${record.roomName}"?`} okText="Xóa" cancelText="Hủy" okType="danger" onConfirm={() => handleDelete(record.id, record.roomName)}>
            <Tooltip title="Xóa"><Button type="text" danger icon={<DeleteOutlined />} /></Tooltip>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div className="master-page-container">
      <Card className="master-card">
        <Row justify="space-between" align="middle" className="page-header-row">
          <Col>
            <Space align="center">
              <HomeOutlined className="page-icon" />
              <div>
                <Title level={4} style={{ margin: 0 }}>Quản lý Phòng khám</Title>
                <Text type="secondary">Danh sách phòng khám và phòng chức năng toàn bệnh viện</Text>
              </div>
            </Space>
          </Col>
          <Col>
            <Space>
              <Input placeholder="Tìm theo tên hoặc mã phòng..." prefix={<SearchOutlined />} value={searchQuery} onChange={handleSearch} style={{ width: 280 }} allowClear />
              <Tooltip title="Tải lại"><Button icon={<ReloadOutlined />} onClick={() => fetchData(searchQuery)} /></Tooltip>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">Thêm phòng mới</Button>
            </Space>
          </Col>
        </Row>

        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `Tổng ${t} phòng` }}
          className="master-table"
        />
      </Card>

      <Modal
        title={editingRecord ? 'Chỉnh sửa thông tin phòng' : 'Thêm phòng mới'}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText={editingRecord ? 'Cập nhật' : 'Tạo mới'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={560}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Row gutter={16}>
            <Col span={10}>
              <Form.Item name="roomCode" label="Mã phòng" rules={[{ required: true, message: 'Nhập mã phòng!' }, { max: 50 }]}>
                <Input placeholder="VD: P101" />
              </Form.Item>
            </Col>
            <Col span={14}>
              <Form.Item name="roomName" label="Tên phòng" rules={[{ required: true, message: 'Nhập tên phòng!' }]}>
                <Input placeholder="VD: Phòng khám Nội 1" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={14}>
              <Form.Item name="departmentId" label="Khoa phụ trách">
                <Select placeholder="Chọn khoa..." allowClear showSearch optionFilterProp="children">
                  {departments.map(d => <Option key={d.id} value={d.id}>{d.name}</Option>)}
                </Select>
              </Form.Item>
            </Col>
            <Col span={10}>
              <Form.Item name="floor" label="Tầng">
                <Input placeholder="VD: Tầng 1" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="active" label="Trạng thái hoạt động" valuePropName="checked">
            <Switch checkedChildren="Hoạt động" unCheckedChildren="Ngừng" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default RoomManagement;
