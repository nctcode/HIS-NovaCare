import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Row, Col, Space, Button, Input, Select, DatePicker, Statistic, Divider, message, Popconfirm } from 'antd';
import { 
  SearchOutlined, 
  EyeOutlined, 
  CloseCircleOutlined,
  DollarOutlined, 
  FileTextOutlined, 
  ClockCircleOutlined, 
  DashboardOutlined 
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import dayjs from 'dayjs';
import { billingApi } from '../../api/billingApi';
import { useAuth } from '../../context/AuthContext';
import { ROLES } from '../../utils/roles';

const { RangePicker } = DatePicker;
const { Option } = Select;

const AccountantDashboard = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  
  const [loading, setLoading] = useState(false);
  const [invoices, setInvoices] = useState([]);
  
  // Filter states
  const [patientIdFilter, setPatientIdFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [dateRange, setDateRange] = useState(null);

  // Statistics states
  const [stats, setStats] = useState({
    pendingCount: 0,
    pendingAmount: 0,
    paidTodayAmount: 0,
    overdueCount: 0,
    totalMonthlyRevenue: 0
  });

  useEffect(() => {
    fetchInvoices();
  }, [patientIdFilter, statusFilter, dateRange]);

  const fetchInvoices = async () => {
    setLoading(true);
    try {
      const params = {};
      if (patientIdFilter) params.patientId = patientIdFilter;
      if (statusFilter && statusFilter !== 'ALL') params.status = statusFilter;
      if (dateRange && dateRange[0] && dateRange[1]) {
        params.fromDate = dateRange[0].startOf('day').toISOString();
        params.toDate = dateRange[1].endOf('day').toISOString();
      }

      const list = await billingApi.filterInvoices(params);
      setInvoices(list);
      calculateStats(list);
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể lấy danh sách hóa đơn');
    } finally {
      setLoading(false);
    }
  };

  const calculateStats = (invoiceList) => {
    let pendingCount = 0;
    let pendingAmount = 0;
    let paidTodayAmount = 0;
    let overdueCount = 0;
    let totalMonthlyRevenue = 0;

    const todayStr = dayjs().format('YYYY-MM-DD');
    const thisMonthStr = dayjs().format('YYYY-MM');

    invoiceList.forEach(inv => {
      // Pending stats
      if (inv.status === 'PENDING' || inv.status === 'PARTIAL') {
        pendingCount++;
        pendingAmount += (inv.patientPayable - inv.paidAmount);
      }
      
      // Overdue stats
      if (inv.status === 'OVERDUE') {
        overdueCount++;
      }

      // Paid today
      inv.payments.forEach(p => {
        const paidDate = dayjs(p.paidAt).format('YYYY-MM-DD');
        const paidMonth = dayjs(p.paidAt).format('YYYY-MM');
        
        if (paidDate === todayStr) {
          paidTodayAmount += p.amount;
        }
        if (paidMonth === thisMonthStr) {
          totalMonthlyRevenue += p.amount;
        }
      });
    });

    setStats({
      pendingCount,
      pendingAmount,
      paidTodayAmount,
      overdueCount,
      totalMonthlyRevenue
    });
  };

  const handleCancelInvoice = async (id) => {
    try {
      await billingApi.cancelInvoice(id);
      message.success('Đã hủy hóa đơn thành công');
      fetchInvoices();
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể hủy hóa đơn');
    }
  };

  const triggerOverdueCheck = async () => {
    try {
      await billingApi.triggerOverdueCheck();
      message.success('Đã cập nhật trạng thái hóa đơn quá hạn');
      fetchInvoices();
    } catch (error) {
      message.error('Lỗi chạy tác vụ cập nhật quá hạn');
    }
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

  const formatVND = (value) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
  };

  const columns = [
    {
      title: 'Mã HĐ',
      dataIndex: 'invoiceNo',
      key: 'invoiceNo',
      render: (text, record) => <a onClick={() => navigate(`/accountant/invoice/${record.id}`)}>{text}</a>
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      render: (text, record) => (
        <div>
          <span style={{ fontWeight: 'bold' }}>{text}</span>
          <br />
          <span style={{ fontSize: '0.8rem', color: '#666' }}>ID: {record.patientId}</span>
        </div>
      )
    },
    {
      title: 'Mã Encounter',
      dataIndex: 'encounterNo',
      key: 'encounterNo',
      render: (text) => text || 'N/A'
    },
    {
      title: 'Tổng tiền',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => formatVND(amount),
      sorter: (a, b) => a.totalAmount - b.totalAmount
    },
    {
      title: 'Bảo hiểm trả',
      dataIndex: 'insuranceAmount',
      key: 'insuranceAmount',
      render: (amount) => formatVND(amount)
    },
    {
      title: 'Phải thanh toán',
      dataIndex: 'patientPayable',
      key: 'patientPayable',
      render: (amount) => <span style={{ fontWeight: 'bold', color: '#1890ff' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Đã trả',
      dataIndex: 'paidAmount',
      key: 'paidAmount',
      render: (amount) => <span style={{ color: '#52c41a' }}>{formatVND(amount)}</span>
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      render: (status) => getStatusTag(status),
      filters: [
        { text: 'Chờ thanh toán', value: 'PENDING' },
        { text: 'Thanh toán một phần', value: 'PARTIAL' },
        { text: 'Đã thanh toán', value: 'PAID' },
        { text: 'Quá hạn', value: 'OVERDUE' },
        { text: 'Đã hủy', value: 'CANCELLED' }
      ],
      onFilter: (value, record) => record.status === value
    },
    {
      title: 'Ngày phát hành',
      dataIndex: 'issuedDate',
      key: 'issuedDate',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Thao tác',
      key: 'action',
      render: (_, record) => (
        <Space size="middle">
          <Button 
            size="small"
            type="primary" 
            ghost
            icon={<EyeOutlined />} 
            onClick={() => navigate(`/accountant/invoice/${record.id}`)}
          >
            Chi tiết
          </Button>
          
          {user.roles.includes(ROLES.ADMIN) && record.status !== 'PAID' && record.status !== 'CANCELLED' && (
            <Popconfirm
              title="Bạn có chắc chắn muốn hủy hóa đơn này?"
              onConfirm={() => handleCancelInvoice(record.id)}
              okText="Đồng ý"
              cancelText="Hủy bỏ"
            >
              <Button 
                size="small"
                danger 
                icon={<CloseCircleOutlined />}
              >
                Hủy HĐ
              </Button>
            </Popconfirm>
          )}
        </Space>
      )
    }
  ];

  return (
    <div className="accountant-dashboard">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <div>
          <h2 style={{ margin: 0 }}>Quản lý Tài chính & Viện phí</h2>
          <span style={{ color: '#666' }}>Theo dõi các giao dịch thanh toán hóa đơn khám bệnh và cấp phát thuốc của bệnh nhân.</span>
        </div>
        <Space>
          {user.roles.includes(ROLES.ADMIN) && (
            <Button onClick={triggerOverdueCheck} icon={<ClockCircleOutlined />}>
              Quét hóa đơn quá hạn
            </Button>
          )}
          <Button type="primary" onClick={() => navigate('/accountant/deposits')}>
            Quản lý tạm ứng
          </Button>
        </Space>
      </div>

      {/* Stats Cards */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #1890ff' }}>
            <Statistic 
              title="Chờ thanh toán (Hóa đơn)" 
              value={stats.pendingCount} 
              prefix={<FileTextOutlined style={{ color: '#1890ff' }} />} 
            />
            <div style={{ marginTop: 8, fontSize: '0.85rem', color: '#666' }}>
              Tổng tiền: <span style={{ fontWeight: 'bold' }}>{formatVND(stats.pendingAmount)}</span>
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #52c41a' }}>
            <Statistic 
              title="Đã thu hôm nay" 
              value={stats.paidTodayAmount} 
              precision={0}
              formatter={(val) => formatVND(val)}
              prefix={<DollarOutlined style={{ color: '#52c41a' }} />} 
            />
            <div style={{ marginTop: 8, fontSize: '0.85rem', color: '#666' }}>
              Ngày {dayjs().format('DD/MM/YYYY')}
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #ff4d4f' }}>
            <Statistic 
              title="Hóa đơn quá hạn" 
              value={stats.overdueCount} 
              valueStyle={{ color: '#ff4d4f' }}
              prefix={<ClockCircleOutlined style={{ color: '#ff4d4f' }} />} 
            />
            <div style={{ marginTop: 8, fontSize: '0.85rem', color: '#666' }}>
              Hạn thanh toán quá 30 ngày
            </div>
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #722ed1' }}>
            <Statistic 
              title="Doanh thu tháng này" 
              value={stats.totalMonthlyRevenue} 
              precision={0}
              formatter={(val) => formatVND(val)}
              prefix={<DashboardOutlined style={{ color: '#722ed1' }} />} 
            />
            <div style={{ marginTop: 8, fontSize: '0.85rem', color: '#666' }}>
              Tháng {dayjs().format('MM/YYYY')}
            </div>
          </Card>
        </Col>
      </Row>

      {/* Filter Panel */}
      <Card title="Bộ lọc tìm kiếm" className="glass-panel" style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]} align="middle">
          <Col xs={24} md={6}>
            <Input 
              placeholder="Nhập ID bệnh nhân..." 
              value={patientIdFilter}
              onChange={(e) => setPatientIdFilter(e.target.value)}
              prefix={<SearchOutlined />}
              allowClear
            />
          </Col>
          <Col xs={24} md={6}>
            <Select 
              placeholder="Chọn trạng thái"
              style={{ width: '100%' }}
              value={statusFilter}
              onChange={setStatusFilter}
            >
              <Option value="ALL">Tất cả trạng thái</Option>
              <Option value="PENDING">Chờ thanh toán</Option>
              <Option value="PARTIAL">Thanh toán một phần</Option>
              <Option value="PAID">Đã thanh toán</Option>
              <Option value="OVERDUE">Quá hạn</Option>
              <Option value="CANCELLED">Đã hủy</Option>
            </Select>
          </Col>
          <Col xs={24} md={8}>
            <RangePicker 
              style={{ width: '100%' }}
              value={dateRange}
              onChange={setDateRange}
            />
          </Col>
          <Col xs={24} md={4}>
            <Button type="default" style={{ width: '100%' }} onClick={() => {
              setPatientIdFilter('');
              setStatusFilter('ALL');
              setDateRange(null);
            }}>
              Đặt lại bộ lọc
            </Button>
          </Col>
        </Row>
      </Card>

      {/* Invoices List */}
      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={invoices} 
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>
    </div>
  );
};

export default AccountantDashboard;
