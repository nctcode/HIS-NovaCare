import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Row, Col, Space, Button, Input, Modal, Form, InputNumber, Select, Statistic, Popconfirm, message, Typography, DatePicker } from 'antd';
import { 
  FileImageOutlined, 
  SearchOutlined, 
  CheckCircleOutlined, 
  PlayCircleOutlined, 
  CalendarOutlined,
  ClockCircleOutlined,
  DashboardOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { risApi } from '../../api/risApi';

const { Title, Text } = Typography;
const { Option } = Select;

const RadiologyTechnicianDashboard = () => {
  const [loading, setLoading] = useState(false);
  const [orders, setOrders] = useState([]);
  
  // Stats
  const [stats, setStats] = useState({
    ordered: 0,
    scheduled: 0,
    inProgress: 0,
    completedToday: 0
  });

  // Filter
  const [patientIdFilter, setPatientIdFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');

  // Modals
  const [scheduleModalVisible, setScheduleModalVisible] = useState(false);
  const [studyModalVisible, setStudyModalVisible] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [processingAction, setProcessingAction] = useState(false);

  const [scheduleForm] = Form.useForm();
  const [studyForm] = Form.useForm();

  useEffect(() => {
    fetchOrders();
  }, [patientIdFilter, statusFilter]);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const params = {};
      if (patientIdFilter) params.patientId = patientIdFilter;
      if (statusFilter && statusFilter !== 'ALL') params.status = statusFilter;

      const list = await risApi.filterOrders(params);
      setOrders(list);
      calculateStats(list);
    } catch (error) {
      message.error('Không thể lấy danh sách yêu cầu chụp chiếu');
    } finally {
      setLoading(false);
    }
  };

  const calculateStats = (list) => {
    let ordered = 0;
    let scheduled = 0;
    let inProgress = 0;
    let completedToday = 0;

    const todayStr = dayjs().format('YYYY-MM-DD');

    list.forEach(o => {
      if (o.status === 'ORDERED') ordered++;
      if (o.status === 'SCHEDULED') scheduled++;
      if (o.status === 'IN_PROGRESS') inProgress++;
      if (o.status === 'COMPLETED' || o.performedAt) {
        const performedDate = dayjs(o.performedAt || o.completedAt).format('YYYY-MM-DD');
        if (performedDate === todayStr) {
          completedToday++;
        }
      }
    });

    setStats({ ordered, scheduled, inProgress, completedToday });
  };

  const handleStartAcquisition = async (id) => {
    try {
      await risApi.startAcquisition(id);
      message.success('Đã xác nhận bắt đầu quá trình chụp chiếu');
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể bắt đầu chụp');
    }
  };

  const handleScheduleSubmit = async (values) => {
    setProcessingAction(true);
    try {
      await risApi.scheduleOrder(selectedOrder.id, {
        scheduledAt: values.scheduledAt.toISOString(),
        roomId: values.roomId
      });
      message.success('Lên lịch chụp thành công');
      setScheduleModalVisible(false);
      scheduleForm.resetFields();
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Lỗi khi lên lịch');
    } finally {
      setProcessingAction(false);
    }
  };

  const handleStudySubmit = async (values) => {
    setProcessingAction(true);
    try {
      // 1. Associate Study metadata
      await risApi.associateStudy(selectedOrder.id, {
        studyUid: values.studyUid,
        studyDescription: values.studyDescription,
        seriesCount: values.seriesCount,
        imageCount: values.imageCount,
        storageSize: values.storageSize * 1024 * 1024, // Convert MB to bytes
        dicomPath: values.dicomPath,
        pacsUid: values.pacsUid,
        studyDate: new Date().toISOString()
      });

      // 2. Complete order status
      await risApi.completeOrder(selectedOrder.id);

      message.success('Đã lưu dữ liệu DICOM PACS và hoàn thành lượt chụp');
      setStudyModalVisible(false);
      studyForm.resetFields();
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Lỗi khi lưu dữ liệu chụp chiếu');
    } finally {
      setProcessingAction(false);
    }
  };

  const openScheduleModal = (order) => {
    setSelectedOrder(order);
    setScheduleModalVisible(true);
    scheduleForm.setFieldsValue({
      scheduledAt: dayjs().add(1, 'hour'),
      roomId: 'Phòng CT-Scanner 01'
    });
  };

  const openStudyModal = (order) => {
    setSelectedOrder(order);
    setStudyModalVisible(true);
    
    // Auto generate mock Study Uid
    const mockUid = '1.2.840.113619.2.134.176283.' + Math.floor(Math.random() * 1000000000);
    const mockPacsId = 'PACS-' + Math.floor(Math.random() * 900000 + 100000);
    
    studyForm.setFieldsValue({
      studyUid: mockUid,
      studyDescription: `Chụp ${order.modalityName} vùng ${order.bodyPart || 'toàn thân'}`,
      seriesCount: 3,
      imageCount: 45,
      storageSize: 24,
      pacsUid: mockPacsId,
      dicomPath: `/data/dicom/${order.orderCode}/${mockUid}.dcm`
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
      ORDERED: { color: 'gold', text: 'Chờ lên lịch' },
      SCHEDULED: { color: 'cyan', text: 'Đã lên lịch' },
      IN_PROGRESS: { color: 'blue', text: 'Đang chụp' },
      COMPLETED: { color: 'green', text: 'Chờ đọc phim' },
      CANCELLED: { color: 'default', text: 'Đã hủy' },
      REJECTED: { color: 'red', text: 'Từ chối' }
    };
    const s = map[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const columns = [
    {
      title: 'Mã chỉ định',
      dataIndex: 'orderCode',
      key: 'orderCode',
      width: '12%',
      render: (code) => <Text strong>{code}</Text>
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      width: '18%',
      render: (name, record) => (
        <div>
          <span style={{ fontWeight: 'bold' }}>{name || 'Chưa đồng bộ'}</span>
          <br />
          <span style={{ fontSize: '0.8rem', color: '#666' }}>ID: {record.patientId}</span>
        </div>
      )
    },
    {
      title: 'Dịch vụ chụp chiếu',
      dataIndex: 'modalityName',
      key: 'modalityName',
      width: '24%',
      render: (name, record) => (
        <div>
          <span>{name}</span>
          <br />
          <Text type="secondary" style={{ fontSize: '0.8rem' }}>Bộ phận: {record.bodyPart || 'Không chỉ định'}</Text>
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
      width: '14%',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Thao tác',
      key: 'action',
      width: '10%',
      render: (_, record) => {
        if (record.status === 'ORDERED') {
          return (
            <Button size="small" type="primary" icon={<CalendarOutlined />} onClick={() => openScheduleModal(record)}>
              Lên lịch
            </Button>
          );
        }
        if (record.status === 'SCHEDULED') {
          return (
            <Button size="small" type="primary" ghost icon={<PlayCircleOutlined />} onClick={() => handleStartAcquisition(record.id)}>
              Chụp phim
            </Button>
          );
        }
        if (record.status === 'IN_PROGRESS') {
          return (
            <Button size="small" type="dashed" icon={<FileImageOutlined />} onClick={() => openStudyModal(record)}>
              Lưu phim
            </Button>
          );
        }
        if (record.status === 'COMPLETED') {
          return (
            <Tag color="success" icon={<CheckCircleOutlined />}>Đã chụp xong</Tag>
          );
        }
        return null;
      }
    }
  ];

  return (
    <div className="radiology-technician-dashboard" style={{ padding: '24px' }}>
      <div className="page-header" style={{ marginBottom: 24 }}>
        <Title level={2} style={{ margin: 0 }}>Hệ thống Quản lý Chẩn đoán Hình ảnh (RIS)</Title>
        <span style={{ color: '#666' }}>Bảng điều phối kỹ thuật viên chụp chiếu (X-Quang, CT-Scanner, Cộng hưởng từ MRI, Siêu âm).</span>
      </div>

      {/* Stats row */}
      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #faad14' }}>
            <Statistic 
              title="Chờ lên lịch" 
              value={stats.ordered} 
              prefix={<ClockCircleOutlined style={{ color: '#faad14' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #13c2c2' }}>
            <Statistic 
              title="Đã lên lịch khám" 
              value={stats.scheduled} 
              prefix={<CalendarOutlined style={{ color: '#13c2c2' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #1890ff' }}>
            <Statistic 
              title="Đang chụp chiếu" 
              value={stats.inProgress} 
              prefix={<PlayCircleOutlined style={{ color: '#1890ff' }} />} 
            />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card className="glass-panel" style={{ borderLeft: '4px solid #52c41a' }}>
            <Statistic 
              title="Thực hiện hôm nay" 
              value={stats.completedToday} 
              prefix={<CheckCircleOutlined style={{ color: '#52c41a' }} />} 
            />
          </Card>
        </Col>
      </Row>

      {/* Filter panel */}
      <Card title="Bộ lọc tìm kiếm chỉ định" className="glass-panel" style={{ marginBottom: 24 }}>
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
              placeholder="Trạng thái"
              style={{ width: '100%' }}
              value={statusFilter}
              onChange={setStatusFilter}
            >
              <Option value="ALL">Tất cả trạng thái</Option>
              <Option value="ORDERED">Chờ lên lịch (ORDERED)</Option>
              <Option value="SCHEDULED">Đã lên lịch (SCHEDULED)</Option>
              <Option value="IN_PROGRESS">Đang chụp (IN_PROGRESS)</Option>
              <Option value="COMPLETED">Đã chụp xong / Chờ đọc kết quả (COMPLETED)</Option>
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

      {/* Schedule Modal */}
      <Modal
        title="Lên lịch hẹn thực hiện chụp chiếu"
        visible={scheduleModalVisible}
        onCancel={() => setScheduleModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        {selectedOrder && (
          <Form
            form={scheduleForm}
            layout="vertical"
            onFinish={handleScheduleSubmit}
          >
            <div style={{ marginBottom: 16 }}>
              <Text strong>Phương thức chỉ định: </Text> 
              <Text type="primary">{selectedOrder.modalityName}</Text>
            </div>

            <Form.Item
              label="Thời gian thực hiện"
              name="scheduledAt"
              rules={[{ required: true, message: 'Chọn ngày giờ thực hiện chụp chiếu' }]}
            >
              <DatePicker showTime style={{ width: '100%' }} format="DD/MM/YYYY HH:mm" />
            </Form.Item>

            <Form.Item
              label="Phòng thực hiện / Máy chụp"
              name="roomId"
              rules={[{ required: true, message: 'Nhập tên phòng hoặc số phòng máy' }]}
            >
              <Select placeholder="Chọn phòng kỹ thuật">
                <Option value="Phòng X-Quang KTS 01">Phòng X-Quang KTS 01 (Phòng 105)</Option>
                <Option value="Phòng CT-Scanner 01">Phòng CT-Scanner 01 (Phòng 107)</Option>
                <Option value="Phòng Cộng hưởng từ MRI 01">Phòng Cộng hưởng từ MRI 01 (Phòng 109)</Option>
                <Option value="Phòng Siêu âm 01">Phòng Siêu âm 01 (Phòng 111)</Option>
              </Select>
            </Form.Item>

            <Space style={{ width: '100%', justifyContent: 'flex-end' }}>
              <Button onClick={() => setScheduleModalVisible(false)}>Hủy</Button>
              <Button type="primary" htmlType="submit" loading={processingAction}>
                Xác nhận lên lịch
              </Button>
            </Space>
          </Form>
        )}
      </Modal>

      {/* Upload Study / Complete Modal */}
      <Modal
        title="Tải lên thông tin hình ảnh chụp phim (DICOM PACS)"
        visible={studyModalVisible}
        onCancel={() => setStudyModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        {selectedOrder && (
          <Form
            form={studyForm}
            layout="vertical"
            onFinish={handleStudySubmit}
          >
            <div style={{ marginBottom: 16, backgroundColor: '#f5f5f5', padding: 12, borderRadius: 6 }}>
              <div><Text strong>Mã chỉ định: </Text> <Text>{selectedOrder.orderCode}</Text></div>
              <div><Text strong>Phương thức chụp: </Text> <Text>{selectedOrder.modalityName}</Text></div>
              <div><Text strong>Vùng chụp chỉ định: </Text> <Text type="warning">{selectedOrder.bodyPart || 'Không chỉ định'}</Text></div>
            </div>

            <Form.Item
              label="Study Instance UID (Mã định danh chẩn đoán)"
              name="studyUid"
              rules={[{ required: true, message: 'Vui lòng nhập Study Instance UID' }]}
            >
              <Input placeholder="1.2.840.113619..." />
            </Form.Item>

            <Form.Item
              label="PACS ID / Mã trạm lưu trữ"
              name="pacsUid"
              rules={[{ required: true, message: 'Nhập mã PACS' }]}
            >
              <Input placeholder="PACS-XXXXX" />
            </Form.Item>

            <Row gutter={16}>
              <Col span={12}>
                <Form.Item
                  label="Số chuỗi ảnh (Series Count)"
                  name="seriesCount"
                  rules={[{ required: true, message: 'Nhập số series' }]}
                >
                  <InputNumber min={1} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
              <Col span={12}>
                <Form.Item
                  label="Tổng số ảnh (Image Count)"
                  name="imageCount"
                  rules={[{ required: true, message: 'Nhập tổng số ảnh' }]}
                >
                  <InputNumber min={1} style={{ width: '100%' }} />
                </Form.Item>
              </Col>
            </Row>

            <Form.Item
              label="Kích thước tệp lưu trữ (MB)"
              name="storageSize"
            >
              <InputNumber min={1} style={{ width: '100%' }} addonAfter="MB" />
            </Form.Item>

            <Form.Item
              label="Đường dẫn lưu tệp DICOM trên máy chủ"
              name="dicomPath"
              rules={[{ required: true, message: 'Nhập đường dẫn lưu tệp' }]}
            >
              <Input placeholder="/data/dicom/study_uid.dcm" />
            </Form.Item>

            <Form.Item
              label="Mô tả buổi chụp (Kỹ thuật viên ghi)"
              name="studyDescription"
            >
              <Input.TextArea placeholder="Nhập mô tả tư thế chụp, liều lượng cản quang (nếu có)..." rows={2} />
            </Form.Item>

            <Space style={{ width: '100%', justifyContent: 'flex-end' }}>
              <Button onClick={() => setStudyModalVisible(false)}>Hủy</Button>
              <Button type="primary" htmlType="submit" loading={processingAction}>
                Xác nhận hoàn thành chụp
              </Button>
            </Space>
          </Form>
        )}
      </Modal>
    </div>
  );
};

export default RadiologyTechnicianDashboard;
