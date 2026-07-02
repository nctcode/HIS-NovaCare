import React, { useState, useEffect } from 'react';
import { Card, Table, Descriptions, Row, Col, Space, Button, Input, Select, InputNumber, Divider, Tag, message, Typography, Popconfirm, List } from 'antd';
import { 
  ArrowLeftOutlined, 
  DollarOutlined, 
  CreditCardOutlined, 
  SafetyCertificateOutlined,
  HistoryOutlined
} from '@ant-design/icons';
import { useParams, useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';
import { billingApi } from '../../api/billingApi';

const { Title, Text } = Typography;
const { Option } = Select;

const InvoiceDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();

  const [loading, setLoading] = useState(false);
  const [invoice, setInvoice] = useState(null);
  const [deposits, setDeposits] = useState([]);
  const [selectedDepositAmount, setSelectedDepositAmount] = useState(0);

  // Payment Form States
  const [paymentMethod, setPaymentMethod] = useState('CASH');
  const [paymentAmount, setPaymentAmount] = useState(0);
  const [referenceNo, setReferenceNo] = useState('');
  const [paymentNotes, setPaymentNotes] = useState('');
  const [processingPayment, setProcessingPayment] = useState(false);

  useEffect(() => {
    fetchInvoiceDetails();
  }, [id]);

  const fetchInvoiceDetails = async () => {
    setLoading(true);
    try {
      const data = await billingApi.getInvoiceById(id);
      setInvoice(data);
      setPaymentAmount(data.patientPayable - data.paidAmount);
      
      // Load patient deposit to check if they have balances to apply
      if (data.patientId) {
        const depList = await billingApi.getPatientDeposits(data.patientId);
        const activeDeps = depList.filter(d => d.status === 'ACTIVE');
        setDeposits(activeDeps);
        
        // Sum total available deposit
        let totalAvail = 0;
        activeDeps.forEach(d => {
          totalAvail += (d.depositAmount - d.usedAmount - d.refundedAmount);
        });
        setSelectedDepositAmount(Math.min(totalAvail, data.patientPayable - data.paidAmount));
      }
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể lấy thông tin chi tiết hóa đơn');
    } finally {
      setLoading(false);
    }
  };

  const handleProcessPayment = async () => {
    if (paymentAmount <= 0) {
      message.warning('Số tiền thanh toán phải lớn hơn 0');
      return;
    }

    setProcessingPayment(true);
    try {
      const payload = {
        invoiceId: parseInt(id),
        paymentMethod,
        amount: paymentAmount,
        referenceNo,
        notes: paymentNotes
      };
      await billingApi.processPayment(payload);
      message.success('Thanh toán giao dịch thành công');
      setReferenceNo('');
      setPaymentNotes('');
      fetchInvoiceDetails();
    } catch (error) {
      message.error(error.response?.data?.message || 'Giao dịch thanh toán thất bại');
    } finally {
      setProcessingPayment(false);
    }
  };

  const handleApplyDeposit = async () => {
    if (selectedDepositAmount <= 0) {
      message.warning('Số tiền trích tạm ứng phải lớn hơn 0');
      return;
    }

    setProcessingPayment(true);
    try {
      await billingApi.applyDepositToInvoice(id, selectedDepositAmount);
      message.success('Áp dụng tạm ứng thanh toán thành công');
      fetchInvoiceDetails();
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể trích trừ từ tài khoản tạm ứng');
    } finally {
      setProcessingPayment(false);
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
    return <Tag color={current.color} style={{ fontSize: '1rem', padding: '4px 12px' }}>{current.text}</Tag>;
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

  if (loading && !invoice) {
    return <Card className="glass-panel" loading={true} style={{ height: 400 }} />;
  }

  if (!invoice) {
    return <Card className="glass-panel"><Text type="danger">Không tìm thấy thông tin hóa đơn</Text></Card>;
  }

  const columns = [
    {
      title: 'Mã Dịch vụ/Thuốc',
      dataIndex: 'serviceCode',
      key: 'serviceCode',
      width: '15%'
    },
    {
      title: 'Tên Dịch vụ/Thuốc',
      dataIndex: 'serviceName',
      key: 'serviceName',
      width: '40%'
    },
    {
      title: 'Phân loại',
      dataIndex: 'referenceType',
      key: 'referenceType',
      width: '15%',
      render: (type) => getRefTypeTag(type)
    },
    {
      title: 'Số lượng',
      dataIndex: 'quantity',
      key: 'quantity',
      width: '10%',
      render: (q) => q || 1
    },
    {
      title: 'Đơn giá',
      dataIndex: 'unitPrice',
      key: 'unitPrice',
      width: '10%',
      render: (price) => formatVND(price)
    },
    {
      title: 'Thành tiền',
      dataIndex: 'amount',
      key: 'amount',
      width: '10%',
      render: (amount) => formatVND(amount)
    }
  ];

  const remainingBalance = invoice.patientPayable - invoice.paidAmount;

  return (
    <div className="invoice-detail">
      <div style={{ marginBottom: 24 }}>
        <Button icon={<ArrowLeftOutlined />} onClick={() => navigate(-1)}> Quay lại</Button>
      </div>

      <Row gutter={[24, 24]}>
        {/* Left Column: Details & Items */}
        <Col xs={24} lg={16}>
          <Card 
            title={
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Space>
                  <DollarOutlined style={{ fontSize: '1.25rem', color: '#1890ff' }} />
                  <span>Chi tiết hóa đơn {invoice.invoiceNo}</span>
                </Space>
                {getStatusTag(invoice.status)}
              </div>
            }
            className="glass-panel"
            style={{ marginBottom: 24 }}
          >
            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="Bệnh nhân">
                <Text strong>{invoice.patientName}</Text> (ID: {invoice.patientId})
              </Descriptions.Item>
              <Descriptions.Item label="Số điện thoại">{invoice.patientPhone || 'N/A'}</Descriptions.Item>
              <Descriptions.Item label="Encounter">{invoice.encounterNo || 'N/A'}</Descriptions.Item>
              <Descriptions.Item label="Ngày phát hành">{dayjs(invoice.issuedDate).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              <Descriptions.Item label="Hạn thanh toán">{invoice.dueDate ? dayjs(invoice.dueDate).format('DD/MM/YYYY') : 'N/A'}</Descriptions.Item>
              <Descriptions.Item label="Ghi chú">{invoice.notes || 'Không có ghi chú'}</Descriptions.Item>
            </Descriptions>

            <Divider orientation="left">Danh sách khoản phí chi tiết</Divider>
            <Table 
              columns={columns} 
              dataSource={invoice.items} 
              rowKey="id"
              pagination={false}
              bordered
            />

            <Row justify="end" style={{ marginTop: 24 }}>
              <Col span={10}>
                <Descriptions column={1} size="small" bordered>
                  <Descriptions.Item label="Tổng tiền viện phí">{formatVND(invoice.totalAmount)}</Descriptions.Item>
                  <Descriptions.Item label="Bảo hiểm đồng chi trả (BHYT)">
                    <span style={{ color: '#52c41a' }}>-{formatVND(invoice.insuranceAmount)}</span>
                  </Descriptions.Item>
                  <Descriptions.Item label="Mức giảm trừ tự chọn">
                    <span style={{ color: '#faad14' }}>-{formatVND(invoice.discountAmount)}</span>
                  </Descriptions.Item>
                  <Descriptions.Item label="Bệnh nhân phải trả">
                    <Text strong type="primary" style={{ fontSize: '1.1rem', color: '#1890ff' }}>
                      {formatVND(invoice.patientPayable)}
                    </Text>
                  </Descriptions.Item>
                  <Descriptions.Item label="Đã đóng">{formatVND(invoice.paidAmount)}</Descriptions.Item>
                  <Descriptions.Item label="Còn lại cần nộp">
                    <Text strong type="danger" style={{ fontSize: '1.1rem' }}>
                      {formatVND(remainingBalance)}
                    </Text>
                  </Descriptions.Item>
                </Descriptions>
              </Col>
            </Row>
          </Card>

          {/* Payment History List */}
          <Card 
            title={
              <Space>
                <HistoryOutlined />
                <span>Lịch sử các giao dịch đóng phí</span>
              </Space>
            }
            className="glass-panel"
          >
            {invoice.payments && invoice.payments.length > 0 ? (
              <List
                itemLayout="horizontal"
                dataSource={invoice.payments}
                renderItem={(payment) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={<CreditCardOutlined style={{ fontSize: '1.5rem', color: '#52c41a' }} />}
                      title={
                        <Space>
                          <Text strong>{formatVND(payment.amount)}</Text>
                          <Tag color="cyan">{payment.paymentMethodDescription}</Tag>
                          {payment.referenceNo && <Text type="secondary">(Mã GD: {payment.referenceNo})</Text>}
                        </Space>
                      }
                      description={
                        <div>
                          <span>Thời gian: {dayjs(payment.paidAt).format('DD/MM/YYYY HH:mm')}</span>
                          <br />
                          <span>Thu ngân thực hiện: {payment.performedBy}</span>
                          {payment.notes && <div>Ghi chú: {payment.notes}</div>}
                        </div>
                      }
                    />
                  </List.Item>
                )}
              />
            ) : (
              <div style={{ textAlign: 'center', padding: '24px 0', color: '#999' }}>Chưa có giao dịch thanh toán nào được thực hiện.</div>
            )}
          </Card>
        </Col>

        {/* Right Column: Perform Payment */}
        <Col xs={24} lg={8}>
          {invoice.status !== 'PAID' && invoice.status !== 'CANCELLED' ? (
            <Space direction="vertical" size="large" style={{ width: '100%' }}>
              {/* Payment Processing Card */}
              <Card 
                title={
                  <Space>
                    <DollarOutlined />
                    <span>Lập phiếu thu tiền viện phí</span>
                  </Space>
                }
                className="glass-panel"
              >
                <Space direction="vertical" size="middle" style={{ width: '100%' }}>
                  <div>
                    <label style={{ display: 'block', marginBottom: 8, fontWeight: 'bold' }}>Phương thức thanh toán</label>
                    <Select 
                      value={paymentMethod} 
                      onChange={setPaymentMethod} 
                      style={{ width: '100%' }}
                    >
                      <Option value="CASH">Tiền mặt</Option>
                      <Option value="CARD">Thanh toán qua thẻ (POS)</Option>
                      <Option value="TRANSFER">Chuyển khoản ngân hàng</Option>
                      <Option value="BANKING">Cổng thanh toán QR/Internet</Option>
                    </Select>
                  </div>

                  <div>
                    <label style={{ display: 'block', marginBottom: 8, fontWeight: 'bold' }}>Số tiền nộp (VND)</label>
                    <InputNumber 
                      min={1000} 
                      max={remainingBalance} 
                      value={paymentAmount} 
                      onChange={setPaymentAmount}
                      formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
                      parser={(value) => value.replace(/\$\s?|(,*)/g, '')}
                      style={{ width: '100%', fontSize: '1.1rem' }} 
                    />
                  </div>

                  <div>
                    <label style={{ display: 'block', marginBottom: 8, fontWeight: 'bold' }}>Số bút toán/Mã tham chiếu GD</label>
                    <Input 
                      placeholder="Ví dụ: Mã giao dịch ngân hàng, số thẻ..." 
                      value={referenceNo}
                      onChange={(e) => setReferenceNo(e.target.value)}
                    />
                  </div>

                  <div>
                    <label style={{ display: 'block', marginBottom: 8, fontWeight: 'bold' }}>Ghi chú phiếu thu</label>
                    <Input.TextArea 
                      placeholder="Nhập ghi chú thu ngân..." 
                      value={paymentNotes}
                      onChange={(e) => setPaymentNotes(e.target.value)}
                      rows={3}
                    />
                  </div>

                  <Popconfirm
                    title="Xác nhận tạo phiếu thu và thực hiện thu viện phí từ bệnh nhân?"
                    onConfirm={handleProcessPayment}
                    okText="Xác nhận"
                    cancelText="Hủy bỏ"
                  >
                    <Button 
                      type="primary" 
                      icon={<DollarOutlined />} 
                      loading={processingPayment}
                      style={{ width: '100%', height: 40 }}
                    >
                      In Phiếu thu & Đóng viện phí
                    </Button>
                  </Popconfirm>
                </Space>
              </Card>

              {/* Patient Deposit Balance Card */}
              {deposits && deposits.length > 0 && (
                <Card 
                  title={
                    <Space>
                      <SafetyCertificateOutlined style={{ color: '#52c41a' }} />
                      <span>Trích trừ từ tài khoản Tạm ứng</span>
                    </Space>
                  }
                  className="glass-panel"
                >
                  <Space direction="vertical" size="middle" style={{ width: '100%' }}>
                    <div>
                      <span>Tài khoản tạm ứng y tế bệnh nhân đang có số dư khả dụng. Bạn có thể trích trừ để thanh toán hóa đơn này.</span>
                    </div>
                    
                    <div>
                      <label style={{ display: 'block', marginBottom: 8, fontWeight: 'bold' }}>Số tiền trích tạm ứng (VND)</label>
                      <InputNumber 
                        min={1000}
                        max={remainingBalance}
                        value={selectedDepositAmount}
                        onChange={setSelectedDepositAmount}
                        formatter={(value) => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')}
                        parser={(value) => value.replace(/\$\s?|(,*)/g, '')}
                        style={{ width: '100%' }}
                      />
                    </div>

                    <Popconfirm
                      title="Trích trừ trực tiếp số tiền này từ khoản tạm ứng nội trú của bệnh nhân?"
                      onConfirm={handleApplyDeposit}
                      okText="Trích trừ"
                      cancelText="Không"
                    >
                      <Button 
                        type="default" 
                        icon={<SafetyCertificateOutlined />} 
                        loading={processingPayment}
                        style={{ width: '100%', border: '1px solid #52c41a', color: '#52c41a' }}
                      >
                        Xác nhận trừ tài khoản tạm ứng
                      </Button>
                    </Popconfirm>
                  </Space>
                </Card>
              )}
            </Space>
          ) : (
            <Card className="glass-panel" style={{ textAlign: 'center', padding: '36px 0' }}>
              <DollarOutlined style={{ fontSize: '3rem', color: '#bfbfbf', marginBottom: 16 }} />
              <h3>Hóa đơn không nợ phí</h3>
              <p style={{ color: '#999' }}>Hóa đơn đã được quyết toán hoàn tất hoặc đã bị hủy trước đó.</p>
            </Card>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default InvoiceDetail;
