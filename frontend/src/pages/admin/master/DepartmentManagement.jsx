import React, { useState, useEffect, useCallback } from 'react';
import {
  Table, Button, Modal, Form, Input, Switch, Space, Tooltip,
  notification, Popconfirm, Tag, Typography, Row, Col, Card
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined,
  ReloadOutlined, ApartmentOutlined
} from '@ant-design/icons';
import { departmentApi } from '../../../services/masterApi';
import './MasterManagement.css';

const { Title, Text } = Typography;

const DepartmentManagement = () => {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [form] = Form.useForm();

  const fetchData = useCallback(async (query = '') => {
    setLoading(true);
    try {
      const result = await departmentApi.getAll(query);
      setData(Array.isArray(result) ? result : []);
    } catch (err) {
      notification.error({ message: 'Lỗi tải dữ liệu', description: err.response?.data?.message || 'Không thể kết nối đến server.' });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchData(); }, [fetchData]);

  const openCreate = () => {
    setEditingRecord(null);
    form.resetFields();
    form.setFieldsValue({ active: true });
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingRecord(record);
    form.setFieldsValue({ code: record.code, name: record.name, description: record.description, active: record.active });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      if (editingRecord) {
        await departmentApi.update(editingRecord.id, values);
        notification.success({ message: 'Cập nhật thành công', description: `Khoa "${values.name}" đã được cập nhật.` });
      } else {
        await departmentApi.create(values);
        notification.success({ message: 'Tạo thành công', description: `Khoa "${values.name}" đã được tạo.` });
      }
      setModalOpen(false);
      fetchData(searchQuery);
    } catch (err) {
      if (err.errorFields) return; // validation error, ignore
      notification.error({ message: 'Lỗi', description: err.response?.data?.message || 'Có lỗi xảy ra.' });
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id, name) => {
    try {
      await departmentApi.delete(id);
      notification.success({ message: 'Đã xóa', description: `Khoa "${name}" đã được xóa.` });
      fetchData(searchQuery);
    } catch (err) {
      notification.error({ message: 'Lỗi xóa', description: err.response?.data?.message || 'Không thể xóa khoa này.' });
    }
  };

  const handleSearch = (e) => {
    const q = e.target.value;
    setSearchQuery(q);
    fetchData(q);
  };

  const columns = [
    { title: 'Mã khoa', dataIndex: 'code', key: 'code', width: 120, render: (v) => <Tag color="blue">{v}</Tag> },
    { title: 'Tên khoa / Phòng ban', dataIndex: 'name', key: 'name', ellipsis: true },
    { title: 'Mô tả', dataIndex: 'description', key: 'description', ellipsis: true, render: (v) => v || <Text type="secondary">—</Text> },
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
          <Popconfirm title={`Xóa khoa "${record.name}"?`} okText="Xóa" cancelText="Hủy" okType="danger" onConfirm={() => handleDelete(record.id, record.name)}>
            <Tooltip title="Xóa">
              <Button type="text" danger icon={<DeleteOutlined />} />
            </Tooltip>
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
              <ApartmentOutlined className="page-icon" />
              <div>
                <Title level={4} style={{ margin: 0 }}>Quản lý Khoa / Phòng ban</Title>
                <Text type="secondary">Danh mục khoa lâm sàng và phòng ban trong bệnh viện</Text>
              </div>
            </Space>
          </Col>
          <Col>
            <Space>
              <Input placeholder="Tìm theo tên hoặc mã..." prefix={<SearchOutlined />} value={searchQuery} onChange={handleSearch} style={{ width: 260 }} allowClear />
              <Tooltip title="Tải lại"><Button icon={<ReloadOutlined />} onClick={() => fetchData(searchQuery)} /></Tooltip>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">Thêm khoa mới</Button>
            </Space>
          </Col>
        </Row>

        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `Tổng ${t} khoa` }}
          className="master-table"
          bordered={false}
        />
      </Card>

      <Modal
        title={editingRecord ? 'Chỉnh sửa thông tin khoa' : 'Thêm khoa / phòng ban mới'}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText={editingRecord ? 'Cập nhật' : 'Tạo mới'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={540}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Row gutter={16}>
            <Col span={10}>
              <Form.Item name="code" label="Mã khoa" rules={[{ required: true, message: 'Nhập mã khoa!' }, { max: 50 }]}>
                <Input placeholder="VD: KNT" style={{ textTransform: 'uppercase' }} />
              </Form.Item>
            </Col>
            <Col span={14}>
              <Form.Item name="name" label="Tên khoa / Phòng ban" rules={[{ required: true, message: 'Nhập tên khoa!' }]}>
                <Input placeholder="VD: Khoa Nội tổng quát" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="description" label="Mô tả">
            <Input.TextArea rows={3} placeholder="Mô tả ngắn về chức năng của khoa..." />
          </Form.Item>
          <Form.Item name="active" label="Trạng thái hoạt động" valuePropName="checked">
            <Switch checkedChildren="Hoạt động" unCheckedChildren="Ngừng" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default DepartmentManagement;
