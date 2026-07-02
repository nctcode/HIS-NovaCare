import React, { useState, useEffect, useCallback } from 'react';
import {
  Table, Button, Modal, Form, Input, Space, Tooltip,
  notification, Popconfirm, Tag, Typography, Row, Col, Card
} from 'antd';
import {
  PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined,
  ReloadOutlined, FileTextOutlined
} from '@ant-design/icons';
import { icd10Api } from '../../../services/masterApi';
import './MasterManagement.css';

const { Title, Text } = Typography;

const Icd10Management = () => {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(false);
  const [modalOpen, setModalOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [form] = Form.useForm();

  const fetchData = useCallback(async (query = '') => {
    setLoading(true);
    try {
      const result = await icd10Api.getAll(query);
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
    form.setFieldsValue({ code: record.code, description: record.description });
    setModalOpen(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);
      if (editingRecord) {
        await icd10Api.update(editingRecord.id, values);
        notification.success({ message: 'Cập nhật thành công', description: `Mã ICD-10 "${values.code}" đã được cập nhật.` });
      } else {
        await icd10Api.create(values);
        notification.success({ message: 'Tạo thành công', description: `Mã ICD-10 "${values.code}" đã được thêm.` });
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

  const handleDelete = async (id, code) => {
    try {
      await icd10Api.delete(id);
      notification.success({ message: 'Đã xóa', description: `Mã ICD-10 "${code}" đã được xóa.` });
      fetchData(searchQuery);
    } catch (err) {
      notification.error({ message: 'Lỗi xóa', description: err.response?.data?.message || 'Không thể xóa mã ICD-10 này.' });
    }
  };

  const handleSearch = (e) => {
    const q = e.target.value;
    setSearchQuery(q);
    fetchData(q);
  };

  const columns = [
    {
      title: 'Mã ICD-10', dataIndex: 'code', key: 'code', width: 130,
      render: (v) => <Tag color="volcano" style={{ fontFamily: 'monospace', fontSize: 13 }}>{v}</Tag>
    },
    { title: 'Tên bệnh / Mô tả', dataIndex: 'description', key: 'description', ellipsis: true },
    {
      title: 'Thao tác', key: 'actions', width: 120, align: 'center',
      render: (_, record) => (
        <Space>
          <Tooltip title="Chỉnh sửa">
            <Button type="text" icon={<EditOutlined />} onClick={() => openEdit(record)} className="btn-edit" />
          </Tooltip>
          <Popconfirm title={`Xóa mã ICD-10 "${record.code}"?`} okText="Xóa" cancelText="Hủy" okType="danger" onConfirm={() => handleDelete(record.id, record.code)}>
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
              <FileTextOutlined className="page-icon" />
              <div>
                <Title level={4} style={{ margin: 0 }}>Quản lý Mã bệnh ICD-10</Title>
                <Text type="secondary">Danh mục mã bệnh quốc tế ICD-10 theo chuẩn Bộ Y Tế Việt Nam</Text>
              </div>
            </Space>
          </Col>
          <Col>
            <Space>
              <Input
                placeholder="Tìm theo mã hoặc tên bệnh..."
                prefix={<SearchOutlined />}
                value={searchQuery}
                onChange={handleSearch}
                style={{ width: 300 }}
                allowClear
              />
              <Tooltip title="Tải lại"><Button icon={<ReloadOutlined />} onClick={() => fetchData(searchQuery)} /></Tooltip>
              <Button type="primary" icon={<PlusOutlined />} onClick={openCreate} className="btn-add">Thêm mã ICD-10</Button>
            </Space>
          </Col>
        </Row>

        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 15, showSizeChanger: true, showTotal: (t) => `Tổng ${t} mã bệnh` }}
          className="master-table"
        />
      </Card>

      <Modal
        title={editingRecord ? 'Chỉnh sửa mã ICD-10' : 'Thêm mã bệnh ICD-10 mới'}
        open={modalOpen}
        onOk={handleSubmit}
        onCancel={() => setModalOpen(false)}
        okText={editingRecord ? 'Cập nhật' : 'Thêm mã bệnh'}
        cancelText="Hủy"
        confirmLoading={loading}
        width={560}
        destroyOnClose
      >
        <Form form={form} layout="vertical" style={{ marginTop: 16 }}>
          <Form.Item name="code" label="Mã ICD-10" rules={[{ required: true, message: 'Nhập mã ICD-10!' }, { max: 20 }]}>
            <Input placeholder="VD: I10, E11, A09..." style={{ fontFamily: 'monospace', textTransform: 'uppercase' }} />
          </Form.Item>
          <Form.Item name="description" label="Tên bệnh / Mô tả" rules={[{ required: true, message: 'Nhập mô tả bệnh!' }]}>
            <Input.TextArea rows={3} placeholder="VD: Bệnh tăng huyết áp vô căn (nguyên phát)" />
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Icd10Management;
