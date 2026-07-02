import React, { useState, useEffect } from 'react';
import { Card, Table, Space, Button, Input, Modal, Form, InputNumber, Tag, Popconfirm, message } from 'antd';
import { 
  PlusOutlined, 
  SearchOutlined, 
  SafetyCertificateOutlined,
  RollbackOutlined 
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { billingApi } from '../../api/billingApi';

const DepositManagement = () => {
  const [loading, setLoading] = useState(false);
  const [deposits, setDeposits] = useState([]);
  
  // Search state
  const [searchPatientId, setSearchPatientId] = useState('');
  
  // Modal state
  const [modalVisible, setModalVisible] = useState(false);
  const [form] = Form.useForm();
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    fetchDeposits();
  }, [searchPatientId]);

  const fetchDeposits = async () => {
    if (!searchPatientId) {
      // If patientId is empty, we don't fetch everything automatically (or fetch the default one if supported,
      // but patient search is required because there is no API to get all deposits globally, only by patient).
      // Let's fallback to searching for patientId = 1 by default so the list is not empty initially.
      setLoading(true);
      try {
        const data = await billingApi.getPatientDeposits(1);
        setDeposits(data);
      } catch (err) {
        console.warn('Failed to load initial deposits for patient 1');
      } finally {
        setLoading(false);
      }
      return;
    }

    setLoading(true);
    try {
      const data = await billingApi.getPatientDeposits(parseInt(searchPatientId));
      setDeposits(data);
    } catch (error) {
      message.error(error.response?.data?.message || 'Không tìm thấy khoản tạm ứng');
      setDeposits([]);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateDeposit = async (values) => {
    setSaving(true);
    try {
      const payload = {
        patientId: parseInt(values.patientId),
        encounterId: values.encounterId ? parseInt(values.encounterId) : null,
        depositAmount: values.depositAmount
      };
      await billingApi.createDeposit(payload);
      message.success('Đã nộp tạm ứng viện phí thành công');
      setModalVisible(false);
      form.resetFields();
      
      // Auto fill search box with the patient we just created deposit for
      setSearchPatientId(values.patientId.toString());
    } catch (error) {
      message.error(error.response?.data?.message || 'Thất bại khi nộp tạm ứng');
    } finally {
      setSaving(false);
    }
  };

  const handleRefundDeposit = async (id) => {
    try {
      await billingApi.refundDeposit(id);
      message.success('Hoàn trả số dư tạm ứng thành công');
      fetchDeposits();
    } catch (error) {
      message.error(error.response?.data?.message || 'Lỗi hoàn trả tạm ứng');
    }
  };

  const formatVND = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
  };

  const getStatusTag = (status) => {
    const map = {
      ACTIVE: { color: 'green', text: 'Khả dụng' },
      USED: { color: 'blue', text: 'Đã sử dụng' },
      REFUNDED: { color: 'default', text: 'Đã hoàn trả' },
      CANCELLED: { color: 'red', text: 'Đã hủy' }
    };
    const current = map[status] || { color: 'default', text: status };
    return <Tag color={current.color}>{current.text}</Tag>;
  };

  const columns = [
    {
      title: 'Mã tạm ứng',
      dataIndex: 'id',
      key: 'id',
      width: '10%'
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      width: '25%',
      render: (text, record) => `${text} (ID: ${record.patientId})`
    },
    {
      title: 'Mã Encounter',
      dataIndex: 'encounterId',
      key: 'encounterId',
      width: '12%',
      render: (id) => id || 'N/A'
    },
    {
      title: 'Số tiền đóng',
      dataIndex: 'depositAmount',
      key: 'depositAmount',
      width: '13%',
      render: (amount) => formatVND(amount)
    },
    {
      title: 'Đã trích trừ',
      dataIndex: 'usedAmount',
      key: 'usedAmount',
      width: '12%',
      render: (amount) => <span style={{ color: '#faad14' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Đã hoàn trả',
      dataIndex: 'refundedAmount',
      key: 'refundedAmount',
      width: '12%',
      render: (amount) => <span style={{ color: '#8c8c8c' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      width: '12%',
      render: (status) => getStatusTag(status)
    },
    {
      title: 'Ngày nộp',
      dataIndex: 'depositDate',
      key: 'depositDate',
      width: '18%',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Quyết toán',
      key: 'action',
      width: '10%',
      render: (_, record) => {
        const remaining = record.depositAmount - record.usedAmount - record.refundedAmount;
        if (record.status === 'ACTIVE' && remaining > 0) {
          return (
            <Popconfirm
              title={`Bạn muốn hoàn trả ${formatVND(remaining)} số dư thừa cho bệnh nhân xuất viện?`}
              onConfirm={() => handleRefundDeposit(record.id)}
              okText="Hoàn trả"
              cancelText="Hủy bỏ"
            >
              <Button 
                size="small"
                type="dashed"
                danger
                icon={<RollbackOutlined />}
              >
                Hoàn dư
              </Button>
            </Popconfirm>
          );
        }
        return null;
      }
    }
  ];

  return (
    <div className="deposit-management">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <div>
          <h2 style={{ margin: 0 }}>Quản lý Tạm ứng Viện phí</h2>
          <span style={{ color: '#666' }}>Theo dõi khoản nộp tạm ứng trước khi nhập viện điều trị nội trú, quyết toán hoàn trả dư nợ.</span>
        </div>
        <Button 
          type="primary" 
          icon={<PlusOutlined />} 
          onClick={() => setModalVisible(true)}
        >
          Nộp Tạm ứng mới
        </Button>
      </div>

      {/* Search Filter Panel */}
      <Card title="Tìm kiếm theo bệnh nhân" className="glass-panel" style={{ marginBottom: 24 }}>
        <Space>
          <Input 
            placeholder="Nhập ID bệnh nhân..." 
            value={searchPatientId}
            onChange={(e) => setSearchPatientId(e.target.value)}
            prefix={<SearchOutlined />}
            style={{ width: 300 }}
            allowClear
          />
          <Button type="primary" onClick={fetchDeposits}>Tìm kiếm</Button>
        </Space>
      </Card>

      {/* List Table */}
      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={deposits} 
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      {/* Create Deposit Modal */}
      <Modal
        title={
          <Space>
            <SafetyCertificateOutlined style={{ color: '#1890ff' }} />
            <span>Nộp tạm ứng viện phí mới</span>
          </Space>
        }
        visible={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleCreateDeposit}
        >
          <Form.Item
            label="ID Bệnh nhân"
            name="patientId"
            rules={[{ required: true, message: 'Vui lòng nhập ID bệnh nhân' }]}
          >
            <InputNumber style={{ width: '100%' }} placeholder="Ví dụ: 1, 2, 3..." min={1} />
          </Form.Item>

          <Form.Item
            label="Mã Lượt khám (Encounter ID - Tùy chọn)"
            name="encounterId"
          >
            <InputNumber style={{ width: '100%' }} placeholder="Nhập Encounter ID nếu nộp theo đợt điều trị" min={1} />
          </Form.Item>

          <Form.Item
            label="Số tiền nộp (VND)"
            name="depositAmount"
            rules={[{ required: true, message: 'Vui lòng nhập số tiền nộp tạm ứng' }]}
          >
            <InputNumber 
              style={{ width: '100%' }} 
              min={50000} 
              formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
              parser={(value) => value.replace(/\$\s?|(,*)/g, '')}
              placeholder="Nhập số tiền nộp tạm ứng..."
            />
          </Form.Item>

          <Form.Item style={{ marginBottom: 0, textAlign: 'right' }}>
            <Space>
              <Button onClick={() => setModalVisible(false)}>Hủy bỏ</Button>
              <Button type="primary" htmlType="submit" loading={saving}>
                Xác nhận nộp tiền
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default DepositManagement;
