import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Space, Button, Typography, Modal, Descriptions, Divider, List, message } from 'antd';
import { 
  FileTextOutlined, 
  EyeOutlined, 
  DollarOutlined, 
  CreditCardOutlined, 
  HistoryOutlined 
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { billingApi } from '../../../api/billingApi';
import { useAuth } from '../../../context/AuthContext';

const { Title, Text } = Typography;

const PatientBilling = () => {
  const { user } = useAuth();
  const patientId = user?.profileId;

  const [loading, setLoading] = useState(false);
  const [invoices, setInvoices] = useState([]);
  
  // Detailed Modal State
  const [selectedInvoice, setSelectedInvoice] = useState(null);
  const [modalVisible, setModalVisible] = useState(false);
  const [loadingDetail, setLoadingDetail] = useState(false);

  useEffect(() => {
    if (patientId) {
      fetchPatientInvoices();
    }
  }, [patientId]);

  const fetchPatientInvoices = async () => {
    setLoading(true);
    try {
      const data = await billingApi.getPatientInvoices(patientId);
      setInvoices(data);
    } catch (error) {
      message.error('Không thể tải lịch sử hóa đơn của bạn');
    } finally {
      setLoading(false);
    }
  };

  const handleViewDetails = async (id) => {
    setLoadingDetail(true);
    setModalVisible(true);
    try {
      const data = await billingApi.getInvoiceById(id);
      setSelectedInvoice(data);
    } catch (error) {
      message.error('Không thể lấy chi tiết hóa đơn này');
      setModalVisible(false);
    } finally {
      setLoadingDetail(false);
    }
  };

  const formatVND = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
  };

  const getStatusTag = (status) => {
    const map = {
      PENDING: { color: 'gold', text: 'Chờ thanh toán' },
      PARTIAL: { color: 'orange', text: 'Thanh toán một phần' },
      PAID: { color: 'green', text: 'Đã thanh toán' },
      OVERDUE: { color: 'red', text: 'Quá hạn' },
      CANCELLED: { color: 'default', text: 'Đã hủy' }
    };
    const current = map[status] || { color: 'default', text: status };
    return <Tag color={current.color}>{current.text}</Tag>;
  };

  const getRefTypeTag = (type) => {
    const map = {
      ENCOUNTER: { color: 'blue', text: 'Khám bệnh' },
      PRESCRIPTION: { color: 'purple', text: 'Thuốc/Vật tư' },
      LAB: { color: 'cyan', text: 'Xét nghiệm' },
      RIS: { color: 'magenta', text: 'Chụp chiếu' }
    };
    const current = map[type] || { color: 'default', text: type || 'Dịch vụ' };
    return <Tag color={current.color}>{current.text}</Tag>;
  };

  const columns = [
    {
      title: 'Mã HĐ',
      dataIndex: 'invoiceNo',
      key: 'invoiceNo',
      render: (text, record) => <a onClick={() => handleViewDetails(record.id)}>{text}</a>
    },
    {
      title: 'Tổng phí phát sinh',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => formatVND(amount)
    },
    {
      title: 'Bảo hiểm (BHYT) chi trả',
      dataIndex: 'insuranceAmount',
      key: 'insuranceAmount',
      render: (amount) => <span style={{ color: '#52c41a' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Bạn cần nộp',
      dataIndex: 'patientPayable',
      key: 'patientPayable',
      render: (amount) => <span style={{ fontWeight: 'bold' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Đã thanh toán',
      dataIndex: 'paidAmount',
      key: 'paidAmount',
      render: (amount) => <span style={{ color: '#1890ff' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Dư nợ còn lại',
      key: 'remaining',
      render: (_, record) => {
        const remaining = record.patientPayable - record.paidAmount;
        return remaining > 0 ? (
          <span style={{ color: '#ff4d4f', fontWeight: 'bold' }}>{formatVND(remaining)}</span>
        ) : (
          <span style={{ color: '#52c41a' }}>Đã đóng đủ</span>
        );
      }
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      render: (status) => getStatusTag(status)
    },
    {
      title: 'Ngày phát hành',
      dataIndex: 'issuedDate',
      key: 'issuedDate',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Chi tiết',
      key: 'action',
      render: (_, record) => (
        <Button 
          size="small" 
          type="primary" 
          ghost 
          icon={<EyeOutlined />} 
          onClick={() => handleViewDetails(record.id)}
        >
          Xem hóa đơn
        </Button>
      )
    }
  ];

  const detailItemColumns = [
    {
      title: 'Mục thu phí',
      dataIndex: 'serviceName',
      key: 'serviceName',
      width: '50%'
    },
    {
      title: 'Loại',
      dataIndex: 'referenceType',
      key: 'referenceType',
      width: '15%',
      render: (type) => getRefTypeTag(type)
    },
    {
      title: 'Số lượng',
      dataIndex: 'quantity',
      key: 'quantity',
      width: '10%'
    },
    {
      title: 'Đơn giá',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      width: '12%',
      render: (price) => formatVND(price)
    },
    {
      title: 'Tổng cộng',
      dataIndex: 'amount',
      key: 'amount',
      width: '13%',
      render: (amount) => formatVND(amount)
    }
  ];

  return (
    <div className="patient-billing">
      <div className="page-header" style={{ marginBottom: 24 }}>
        <h2 style={{ margin: 0 }}>Lịch sử Hóa đơn & Viện phí</h2>
        <span style={{ color: '#666' }}>Tra cứu, tải biên lai và theo dõi lịch sử thanh toán các đợt khám chữa bệnh của bạn tại Care Clinic.</span>
      </div>

      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={invoices} 
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      {/* Invoice Detail Read-only Modal */}
      <Modal
        title={
          <Space>
            <FileTextOutlined style={{ color: '#1890ff' }} />
            <span>Chi tiết hóa đơn viện phí</span>
          </Space>
        }
        visible={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setModalVisible(false)}>
            Đóng lại
          </Button>
        ]}
        width={800}
        destroyOnClose
      >
        {loadingDetail || !selectedInvoice ? (
          <div style={{ padding: 40, textAlign: 'center' }}>
            <Text type="secondary">Đang tải chi tiết hóa đơn...</Text>
          </div>
        ) : (
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
              <Title level={4} style={{ margin: 0 }}>Số hiệu: {selectedInvoice.invoiceNo}</Title>
              {getStatusTag(selectedInvoice.status)}
            </div>

            <Descriptions column={2} bordered size="small" style={{ marginBottom: 20 }}>
              <Descriptions.Item label="Họ tên bệnh nhân">{selectedInvoice.patientName}</Descriptions.Item>
              <Descriptions.Item label="Mã lượt khám EMR">{selectedInvoice.encounterNo || 'N/A'}</Descriptions.Item>
              <Descriptions.Item label="Ngày lập">{dayjs(selectedInvoice.issuedDate).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              <Descriptions.Item label="Hạn thanh toán">{selectedInvoice.dueDate ? dayjs(selectedInvoice.dueDate).format('DD/MM/YYYY') : 'N/A'}</Descriptions.Item>
              <Descriptions.Item label="Ghi chú" span={2}>{selectedInvoice.notes || 'N/A'}</Descriptions.Item>
            </Descriptions>

            <Divider orientation="left">Bảng kê khai chi tiết chi phí</Divider>
            <Table 
              columns={detailItemColumns} 
              dataSource={selectedInvoice.items} 
              rowKey="id"
              pagination={false}
              size="small"
              bordered
            />

            <Row justify="end" style={{ marginTop: 16 }}>
              <Col span={12}>
                <Descriptions column={1} size="small" bordered>
                  <Descriptions.Item label="Tổng phí phát sinh">{formatVND(selectedInvoice.totalAmount)}</Descriptions.Item>
                  <Descriptions.Item label="BHYT chi trả">
                    <span style={{ color: '#52c41a' }}>-{formatVND(selectedInvoice.insuranceAmount)}</span>
                  </Descriptions.Item>
                  <Descriptions.Item label="Được giảm giá">
                    <span style={{ color: '#faad14' }}>-{formatVND(selectedInvoice.discountAmount)}</span>
                  </Descriptions.Item>
                  <Descriptions.Item label="Bạn cần đóng">
                    <Text strong style={{ color: '#1890ff' }}>{formatVND(selectedInvoice.patientPayable)}</Text>
                  </Descriptions.Item>
                  <Descriptions.Item label="Đã thanh toán">{formatVND(selectedInvoice.paidAmount)}</Descriptions.Item>
                  <Descriptions.Item label="Còn nợ">
                    <Text strong type="danger">{formatVND(selectedInvoice.patientPayable - selectedInvoice.paidAmount)}</Text>
                  </Descriptions.Item>
                </Descriptions>
              </Col>
            </Row>

            {selectedInvoice.payments && selectedInvoice.payments.length > 0 && (
              <div style={{ marginTop: 24 }}>
                <Divider orientation="left">
                  <Space>
                    <HistoryOutlined />
                    <span>Lịch sử giao dịch đóng tiền</span>
                  </Space>
                </Divider>
                <List
                  size="small"
                  dataSource={selectedInvoice.payments}
                  renderItem={(payment) => (
                    <List.Item>
                      <List.Item.Meta
                        avatar={<CreditCardOutlined style={{ color: '#52c41a' }} />}
                        title={
                          <Space>
                            <Text strong>{formatVND(payment.amount)}</Text>
                            <Tag color="cyan">{payment.paymentMethodDescription}</Tag>
                            {payment.referenceNo && <Text type="secondary">(Mã GD: {payment.referenceNo})</Text>}
                          </Space>
                        }
                        description={`Vào lúc: ${dayjs(payment.paidAt).format('DD/MM/YYYY HH:mm')} | Nhân viên thu ngân: ${payment.performedBy}`}
                      />
                    </List.Item>
                  )}
                />
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PatientBilling;
