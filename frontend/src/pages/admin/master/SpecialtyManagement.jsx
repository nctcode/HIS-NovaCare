import React, { useState, useEffect, useCallback } from 'react';
import {
  Table, Button, Modal, Form, Input, Space, Tooltip,
  notification, Popconfirm, Tag, Typography, Row, Col, Card
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined,
  ReloadOutlined, MedicineBoxOutlined
} from '@ant-design/icons';
import { specialtyApi } from '../../../services/masterApi';
import './MasterManagement.css';

const { Title, Text } = Typography;

const SpecialtyManagement = () => {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [form] = Form.useForm();

  const fetchData = useCallback(async (query = '') => {
    setLoading(true);
    try {
      const result = await specialtyApi.getAll(query);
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
    setModalOpen(true);
  };

  const openEdit = (record) => {
    setEditingRecord(record);
    form.setFieldsValue({ code: record.code, name: record.name });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      if (editingRecord) {
        await specialtyApi.update(editingRecord.id, values);
        notification.success({ message: 'Cập nhật thành công', description: `Chuyên khoa "${values.name}" đã được cập nhật.` });
      } else {
        await specialtyApi.create(values);
        notification.success({ message: 'Tạo thành công', description: `Chuyên khoa "${values.name}" đã được tạo.` });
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
      await specialtyApi.delete(id);
      notification.success({ message: 'Đã xóa', description: `Chuyên khoa "${name}" đã được xóa.` });
      fetchData(searchQuery);
    } catch (err) {
      notification.error({ message: 'Lỗi xóa', description: err.response?.data?.message || 'Không thể xóa chuyên khoa này.' });
    }
  };

  const handleSearch = (e) => {
    const q = e.target.value;
    setSearchQuery(q);
    fetchData(q);
  };

  const columns = [
    { title: '#', render: (_, __, idx) => idx + 1, width: 60, align: 'center' },
    { title: 'Mã chuyên khoa', dataIndex: 'code', key: 'code', width: 160, render: (v) => <Tag color="cyan">{v}</Tag> },
    { title: 'Tên chuyên khoa', dataIndex: 'name', key: 'name', ellipsis: true },
    {
      title: 'Thao tác', key: 'actions', width: 120, align: 'center',
      render: (_, record) => (
        <Space>
          <Tooltip title="Chỉnh sửa">
            <Button type="text" icon={<EditOutlined />} onClick={() => openEdit(record)} className="btn-edit" />
          </Tooltip>
          <Popconfirm title={`Xóa chuyên khoa "${record.name}"?`} okText="Xóa" cancelText="Hủy" okType="danger" onConfirm={() => handleDelete(record.id, record.name)}>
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
              <MedicineBoxOutlined className="page-icon" />
              <div>
                <Title level={4} style={{ margin: 0 }}>Quản lý Chuyên khoa</Title>
                <Text type="secondary">Danh mục các chuyên khoa y tế trong bệnh viện</Text>
              </div>
            </Space>
          </Col>
          <Col>
            <Space>
              <Input placeholder="Tìm theo tên hoặc mã..." prefix={<SearchOutlined />} value={searchQuery} onChange={handleSearch} style={{ width: 260 }} allowClear />
              <Tooltip title="Tải lại"><Button icon={<ReloadOutlined />} onClick={() => fetchData(searchQuery)} /></Tooltip>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">Thêm chuyên khoa</Button>
            </Space>
          </Col>
        </Row>

        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10, showSizeChanger: true, showTotal: (t) => `Tổng ${t} chuyên khoa` }}
          className="master-table"
        />
      </Card>

      <Modal
        title={editingRecord ? 'Chỉnh sửa chuyên khoa' : 'Thêm chuyên khoa mới'}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText={editingRecord ? 'Cập nhật' : 'Tạo mới'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={480}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="code" label="Mã chuyên khoa" rules={[{ required: true, message: 'Nhập mã chuyên khoa!' }, { max: 50 }]}>
            <Input placeholder="VD: TIM_MACH" />
          </Form.Item>
          <Form.Item name="name" label="Tên chuyên khoa" rules={[{ required: true, message: 'Nhập tên chuyên khoa!' }]}>
            <Input placeholder="VD: Tim mạch học" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default SpecialtyManagement;
