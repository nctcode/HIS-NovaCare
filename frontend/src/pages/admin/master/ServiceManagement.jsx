import React, { useState, useEffect, useCallback } from 'react';
import {
  Table, Button, Modal, Form, Input, InputNumber, Switch, Space,
  Tooltip, notification, Popconfirm, Tag, Typography, Row, Col, Card
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined,
  ReloadOutlined, HeartOutlined
} from '@ant-design/icons';
import { serviceCatalogApi } from '../../../services/masterApi';
import './MasterManagement.css';

const { Title, Text } = Typography;

const formatCurrency = (amount) =>
  new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);

const ServiceManagement = () => {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [form] = Form.useForm();

  const fetchData = useCallback(async (query = '') => {
    setLoading(true);
    try {
      const result = await serviceCatalogApi.getAll(query);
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
    form.setFieldsValue({
      serviceCode: record.serviceCode,
      serviceName: record.serviceName,
      price: record.price,
      active: record.active,
    });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      if (editingRecord) {
        await serviceCatalogApi.update(editingRecord.id, values);
        notification.success({ message: 'Cập nhật thành công', description: `Dịch vụ "${values.serviceName}" đã được cập nhật.` });
      } else {
        await serviceCatalogApi.create(values);
        notification.success({ message: 'Tạo thành công', description: `Dịch vụ "${values.serviceName}" đã được thêm.` });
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
      await serviceCatalogApi.delete(id);
      notification.success({ message: 'Đã xóa', description: `Dịch vụ "${name}" đã được xóa.` });
      fetchData(searchQuery);
    } catch (err) {
      notification.error({ message: 'Lỗi xóa', description: err.response?.data?.message || 'Không thể xóa dịch vụ này.' });
    }
  };

  const handleSearch = (e) => {
    const q = e.target.value;
    setSearchQuery(q);
    fetchData(q);
  };

  const columns = [
    {
      title: 'Mã dịch vụ', dataIndex: 'serviceCode', key: 'serviceCode', width: 130,
      render: (v) => <Tag color="orange" style={{ fontFamily: 'monospace' }}>{v}</Tag>
    },
    { title: 'Tên dịch vụ y tế', dataIndex: 'serviceName', key: 'serviceName', ellipsis: true },
    {
      title: 'Giá dịch vụ', dataIndex: 'price', key: 'price', width: 160, align: 'right',
      render: (v) => <Text strong style={{ color: '#0052cc' }}>{formatCurrency(v)}</Text>,
      sorter: (a, b) => a.price - b.price,
    },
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
          <Popconfirm
            title={`Xóa dịch vụ "${record.serviceName}"?`}
            okText="Xóa" cancelText="Hủy" okType="danger"
            onConfirm={() => handleDelete(record.id, record.serviceName)}
          >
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
              <HeartOutlined className="page-icon" />
              <div>
                <Title level={4} style={{ margin: 0 }}>Quản lý Dịch vụ Y tế</Title>
                <Text type="secondary">Danh mục dịch vụ kỹ thuật y tế và biểu giá viện phí</Text>
              </div>
            </Space>
          </Col>
          <Col>
            <Space>
              <Input
                placeholder="Tìm theo tên hoặc mã dịch vụ..."
                prefix={<SearchOutlined />}
                value={searchQuery}
                onChange={handleSearch}
                style={{ width: 300 }}
                allowClear
              />
              <Tooltip title="Tải lại"><Button icon={<ReloadOutlined />} onClick={() => fetchData(searchQuery)} /></Tooltip>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">
                Thêm dịch vụ
              </Button>
            </Space>
          </Col>
        </Row>

        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `Tổng ${t} dịch vụ` }}
          className="master-table"
        />
      </Card>

      <Modal
        title={editingRecord ? 'Chỉnh sửa dịch vụ y tế' : 'Thêm dịch vụ y tế mới'}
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
              <Form.Item
                name="serviceCode"
                label="Mã dịch vụ"
                rules={[{ required: true, message: 'Nhập mã dịch vụ!' }, { max: 50 }]}
              >
                <Input placeholder="VD: DV-001" style={{ fontFamily: 'monospace' }} />
              </Form.Item>
            </Col>
            <Col span={14}>
              <Form.Item
                name="serviceName"
                label="Tên dịch vụ"
                rules={[{ required: true, message: 'Nhập tên dịch vụ!' }]}
              >
                <Input placeholder="VD: Khám lâm sàng thông thường" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item
            name="price"
            label="Giá dịch vụ (VNĐ)"
            rules={[
              { required: true, message: 'Nhập giá dịch vụ!' },
              { type: 'number', min: 0, message: 'Giá không được âm!' }
            ]}
          >
            <InputNumber
              style={{ width: '100%' }}
              formatter={(v) => `${v}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
              parser={(v) => v.replace(/,/g, '')}
              placeholder="VD: 150000"
              min={0}
              step={10000}
              addonAfter="đ"
            />
          </Form.Item>
          <Form.Item name="active" label="Trạng thái hoạt động" valuePropName="checked">
            <Switch checkedChildren="Hoạt động" unCheckedChildren="Ngừng" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ServiceManagement;
