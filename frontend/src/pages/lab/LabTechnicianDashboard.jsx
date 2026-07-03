import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Row, Col, Space, Button, Input, Modal, Form, InputNumber, Select, Radio, Statistic, Popconfirm, message, Typography } from 'antd';
import { 
  ExperimentOutlined, 
  SearchOutlined, 
  CheckCircleOutlined, 
  PlayCircleOutlined, 
  FormOutlined,
  ClockCircleOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { labApi } from '../../api/labApi';

const { Title, Text } = Typography;
const { Option } = Select;

const LabTechnicianDashboard = () => {
  const [loading, setLoading] = useState(false);
  const [orders, setOrders] = useState([]);
  
  // Stats
  const [stats, setStats] = useState({
    ordered: 0,
    collected: 0,
    inProgress: 0,
    completedToday: 0
  });

  // Filter
  const [patientIdFilter, setPatientIdFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  // Modals
  const [collectModalVisible, setCollectModalVisible] = useState(false);
  const [resultModalVisible, setResultModalVisible] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [processingAction, setProcessingAction] = useState(false);

  const [collectForm] = Form.useForm();
  const [resultForm] = Form.useForm();

  useEffect(() => {
    fetchOrders();
  }, [patientIdFilter, statusFilter]);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const params = {};
      if (patientIdFilter) params.patientId = patientIdFilter;
      if (statusFilter && statusFilter !== 'ALL') params.status = statusFilter;

      const list = await labApi.filterLabOrders(params);
      setOrders(list);
      calculateStats(list);
    } catch (error) {
      message.error('Không thể lấy danh sách yêu cầu xét nghiệm');
    } finally {
      setLoading(false);
    }
  };

  const calculateStats = (list) => {
    let ordered = 0;
    let collected = 0;
    let inProgress = 0;
    let completedToday = 0;

    const todayStr = dayjs().format('YYYY-MM-DD');

    list.forEach(o => {
      if (o.status === 'ORDERED') ordered++;
      if (o.status === 'COLLECTED') collected++;
      if (o.status === 'IN_PROGRESS') inProgress++;
      if (o.status === 'COMPLETED') {
        const completedDate = dayjs(o.completedAt).format('YYYY-MM-DD');
        if (completedDate === todayStr) {
          completedToday++;
        }
      }
    });

    setStats({ ordered, collected, inProgress, completedToday });
  };

  const handleStartProcessing = async (id) => {
    try {
      await labApi.startProcessing(id);
      message.success('Đã nhận mẫu và bắt đầu tiến hành xét nghiệm');
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể bắt đầu xét nghiệm');
    }
  };

  const handleCollectSampleSubmit = async (values) => {
    setProcessingAction(true);
    try {
      await labApi.collectSample(selectedOrder.id, {
        sampleType: values.sampleType,
        containerType: values.containerType,
        quantity: values.quantity,
        storageLocation: values.storageLocation,
        notes: values.notes
      });
      message.success('Lấy mẫu bệnh phẩm thành công');
      setCollectModalVisible(false);
      collectForm.resetFields();
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Lỗi khi lấy mẫu');
    } finally {
      setProcessingAction(false);
    }
  };

  const handleResultSubmit = async (values) => {
    setProcessingAction(true);
    try {
      await labApi.submitResult(selectedOrder.id, {
        resultValue: values.resultValue,
        isAbnormal: values.isAbnormal,
        abnormalFlag: values.abnormalFlag,
        interpretedText: values.interpretedText
      });
      message.success('Nhập và duyệt kết quả xét nghiệm thành công');
      setResultModalVisible(false);
      resultForm.resetFields();
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Lỗi khi lưu kết quả');
    } finally {
      setProcessingAction(false);
    }
  };

  const openCollectModal = (order) => {
    setSelectedOrder(order);
    setCollectModalVisible(true);
    collectForm.setFieldsValue({
      sampleType: order.sampleType || 'Máu toàn phần',
      containerType: 'Ống EDTA (nắp tím)',
      quantity: '2 ml'
    });
  };

  const openResultModal = (order) => {
    setSelectedOrder(order);
    setResultModalVisible(true);
    resultForm.setFieldsValue({
      isAbnormal: false,
      abnormalFlag: 'NORMAL',
      resultValue: ''
    });
  };

  const getPriorityTag = (priority) => {
    const map = {
      ROUTINE: { color: 'blue', text: 'Thường quy' },
      URGENT: { color: 'orange', text: 'Khẩn' },
      STAT: { color: 'red', text: 'Cấp cứu' }
    };
    const p = map[priority] || { color: 'default', text: priority };
    return <Tag color={p.color}>{p.text}</Tag>;
  };

  const getStatusTag = (status) => {
    const map = {
      ORDERED: { color: 'gold', text: 'Chờ lấy mẫu' },
      COLLECTED: { color: 'cyan', text: 'Đã lấy mẫu' },
      IN_PROGRESS: { color: 'blue', text: 'Đang xét nghiệm' },
      COMPLETED: { color: 'green', text: 'Đã có kết quả' },
      CANCELLED: { color: 'default', text: 'Đã hủy' },
      REJECTED: { color: 'red', text: 'Từ chối' }
    };
    const s = map[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const columns = [
    {
      title: 'Mã xét nghiệm',
      dataIndex: 'orderCode',
      key: 'orderCode',
      width: '15%'
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      width: '20%',
      render: (name, record) => (
        <div>
          <span style={{ fontWeight: 'bold' }}>{name || 'Chưa đồng bộ'}</span>
          <br />
          <span style={{ fontSize: '0.8rem', color: '#666' }}>ID: {record.patientId}</span>
        </div>
      )
    },
    {
      title: 'Tên xét nghiệm',
      dataIndex: 'testName',
      key: 'testName',
      width: '25%',
      render: (name, record) => (
        <div>
          <span>{name}</span>
          <br />
          <Text code style={{ fontSize: '0.75rem' }}>{record.testCode}</Text>
        </div>
      )
    },
    {
      title: 'Độ ưu tiên',
      dataIndex: 'priority',
      key: 'priority',
      width: '10%',
      render: (p) => getPriorityTag(p)
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      width: '12%',
      render: (s) => getStatusTag(s)
    },
    {
      title: 'Chỉ định lúc',
      dataIndex: 'orderedAt',
      key: 'orderedAt',
      width: '18%',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Thao tác',
      key: 'action',
      width: '15%',
      render: (_, record) => {
        if (record.status === 'ORDERED') {
          return (
            <Button size="small" type="primary" onClick={() => openCollectModal(record)}>
              Lấy mẫu
            </Button>
          );
        }
        if (record.status === 'COLLECTED') {
          return (
            <Button size="small" type="primary" ghost icon={<PlayCircleOutlined />} onClick={() => handleStartProcessing(record.id)}>
              Chạy XN
            </Button>
          );
        }
        if (record.status === 'IN_PROGRESS') {
          return (
            <Button size="small" type="dashed" icon={<FormOutlined />} onClick={() => openResultModal(record)}>
              Nhập kết quả
            </Button>
          );
        }
        if (record.status === 'COMPLETED') {
          return (
            <Tag color="success" icon={<CheckCircleOutlined />}>Hoàn thành</Tag>
          );
        }
        return null;
      }
    }
  ];

  return (
    <div className="lab-technician-dashboard">
      <div className="page-header" style={{ marginBottom: 24 }}>
        <h2 style={{ margin: 0 }}>Hệ thống Quản lý Xét nghiệm (LIS)</h2>
        <span style={{ color: '#666' }}>Theo dõi danh sách chỉ định xét nghiệm lâm sàng, quản lý lấy mẫu bệnh phẩm, phân tích và trả kết quả.</span>
      </div>

      {/* Stats row */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #faad14' }}>
            <Statistic 
              title="Chờ lấy mẫu" 
              value={stats.ordered} 
              prefix={<ClockCircleOutlined style={{ color: '#faad14' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #13c2c2' }}>
            <Statistic 
              title="Đã có mẫu (Chờ chạy)" 
              value={stats.collected} 
              prefix={<ExperimentOutlined style={{ color: '#13c2c2' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #1890ff' }}>
            <Statistic 
              title="Đang phân tích" 
              value={stats.inProgress} 
              prefix={<PlayCircleOutlined style={{ color: '#1890ff' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #52c41a' }}>
            <Statistic 
              title="Hoàn thành hôm nay" 
              value={stats.completedToday} 
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />} 
            />
          </Card>
        </Col>
      </Row>

      {/* Filter panel */}
      <Card title="Bộ lọc tìm kiếm" className="glass-panel" style={{ marginBottom: 24 }}>
        <Row gutter={[16, 16]}>
          <Col xs={24} md={10}>
            <Input 
              placeholder="Nhập ID bệnh nhân..." 
              value={patientIdFilter}
              onChange={(e) => setPatientIdFilter(e.target.value)}
              prefix={<SearchOutlined />}
              allowClear
            />
          </Col>
          <Col xs={24} md={10}>
            <Select 
              placeholder="Trạng thái xét nghiệm"
              style={{ width: '100%' }}
              value={statusFilter}
              onChange={setStatusFilter}
            >
              <Option value="ALL">Tất cả trạng thái</Option>
              <Option value="ORDERED">Chờ lấy mẫu (ORDERED)</Option>
              <Option value="COLLECTED">Đã lấy mẫu (COLLECTED)</Option>
              <Option value="IN_PROGRESS">Đang phân tích (IN_PROGRESS)</Option>
              <Option value="COMPLETED">Đã có kết quả (COMPLETED)</Option>
              <Option value="CANCELLED">Đã hủy (CANCELLED)</Option>
            </Select>
          </Col>
          <Col xs={24} md={4}>
            <Button style={{ width: '100%' }} onClick={() => {
              setPatientIdFilter('');
              setStatusFilter('ALL');
            }}>Đặt lại bộ lọc</Button>
          </Col>
        </Row>
      </Card>

      {/* Data Table */}
      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={orders} 
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      {/* Collect Sample Modal */}
      <Modal
        title="Thu nhận mẫu bệnh phẩm"
        visible={collectModalVisible}
        onCancel={() => setCollectModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        {selectedOrder && (
          <Form
            form={collectForm}
            layout="vertical"
            onFinish={handleCollectSampleSubmit}
          >
            <div style={{ marginBottom: 16 }}>
              <Text strong>Xét nghiệm chỉ định: </Text> 
              <Text type="primary">{selectedOrder.testName} ({selectedOrder.testCode})</Text>
            </div>

            <Form.Item
              label="Loại bệnh phẩm"
              name="sampleType"
              rules={[{ required: true, message: 'Nhập loại mẫu bệnh phẩm' }]}
            >
              <Input placeholder="Máu toàn phần, huyết thanh, nước tiểu..." />
            </Form.Item>

            <Form.Item
              label="Loại ống chứa / Vật dụng"
              name="containerType"
              rules={[{ required: true, message: 'Nhập loại dụng cụ chứa mẫu' }]}
            >
              <Input placeholder="Ví dụ: Ống EDTA nắp tím, ống Gel nắp vàng, lọ nhựa..." />
            </Form.Item>

            <Form.Item
              label="Thể tích / Số lượng mẫu lấy"
              name="quantity"
            >
              <Input placeholder="Ví dụ: 2 ml, 10 ml..." />
            </Form.Item>

            <Form.Item
              label="Vị trí lưu trữ mẫu (Storage Box)"
              name="storageLocation"
            >
              <Input placeholder="Ví dụ: Khay máu 1, Tủ mát A..." />
            </Form.Item>

            <Form.Item
              label="Ghi chú lúc lấy mẫu"
              name="notes"
            >
              <Input.TextArea placeholder="Nhập ghi chú kỹ thuật viên..." rows={2} />
            </Form.Item>

            <Space style={{ width: '100%', justifyContent: 'flex-end' }}>
              <Button onClick={() => setCollectModalVisible(false)}>Hủy</Button>
              <Button type="primary" htmlType="submit" loading={processingAction}>
                Xác nhận lấy mẫu
              </Button>
            </Space>
          </Form>
        )}
      </Modal>

      {/* Enter Result Modal */}
      <Modal
        title="Nhập và phê duyệt kết quả xét nghiệm"
        visible={resultModalVisible}
        onCancel={() => setResultModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        {selectedOrder && (
          <Form
            form={resultForm}
            layout="vertical"
            onFinish={handleResultSubmit}
          >
            <div style={{ marginBottom: 16, backgroundColor: '#f5f5f5', padding: 12, borderRadius: 6 }}>
              <div><Text strong>Xét nghiệm: </Text> <Text>{selectedOrder.testName}</Text></div>
              <div><Text strong>Khoảng quy chiếu tiêu chuẩn: </Text> <Text type="warning">{selectedOrder.result?.referenceRange || 'Xem danh mục'}</Text></div>
              <div><Text strong>Đơn vị đo: </Text> <Text>{selectedOrder.result?.unit || 'N/A'}</Text></div>
            </div>

            <Form.Item
              label="Giá trị kết quả đo"
              name="resultValue"
              rules={[{ required: true, message: 'Vui lòng nhập giá trị đo được' }]}
            >
              <Input placeholder="Nhập trị số (ví dụ: 5.2, 95, Âm tính...)" style={{ fontSize: '1.1rem' }} />
            </Form.Item>

            <Form.Item
              label="Đánh giá chỉ số bất thường?"
              name="isAbnormal"
              valuePropName="checked"
            >
              <Radio.Group>
                <Radio value={false}>Bình thường (NORMAL)</Radio>
                <Radio value={true}>Bất thường (ABNORMAL)</Radio>
              </Radio.Group>
            </Form.Item>

            <Form.Item
              label="Mức độ cảnh báo (Flag)"
              name="abnormalFlag"
            >
              <Select>
                <Option value="NORMAL">Bình thường (NORMAL)</Option>
                <Option value="HIGH">Vượt giới hạn trên (HIGH)</Option>
                <Option value="LOW">Dưới giới hạn dưới (LOW)</Option>
                <Option value="CRITICAL">Nguy kịch / Báo động đỏ (CRITICAL)</Option>
              </Select>
            </Form.Item>

            <Form.Item
              label="Ý kiến diễn giải kết quả"
              name="interpretedText"
            >
              <Input.TextArea placeholder="Nhập diễn giải chuyên môn..." rows={3} />
            </Form.Item>

            <Space style={{ width: '100%', justifyContent: 'flex-end' }}>
              <Button onClick={() => setResultModalVisible(false)}>Hủy</Button>
              <Button type="primary" htmlType="submit" loading={processingAction}>
                Duyệt và trả kết quả
              </Button>
            </Space>
          </Form>
        )}
      </Modal>
    </div>
  );
};

export default LabTechnicianDashboard;
