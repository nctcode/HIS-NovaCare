import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, Select, Space, Tag, Popconfirm,
  notification, Row, Col, Typography, Empty, Avatar, Checkbox,
  Tabs, Badge
} from 'antd';
import {
  CalendarOutlined, CheckCircleOutlined, UserOutlined, ClockCircleOutlined,
  StopOutlined, ReloadOutlined, TeamOutlined, UserAddOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { appointmentApi } from '../../../services/appointmentApi';
import { queueApi } from '../../../services/queueApi';
import { doctorApi } from '../../../services/scheduleApi';
import './ReceptionistQueue.css';

const { Title, Text } = Typography;
const { Option } = Select;
const { TabPane } = Tabs;

const ReceptionistQueue = () => {
  const [appointments, setAppointments] = useState([]);
  const [doctors, setDoctors] = useState([]);
  const [selectedDoctorId, setSelectedDoctorId] = useState(null);
  
  // Doctor's active queue tickets
  const [doctorQueue, setDoctorQueue] = useState([]);
  const [currentServing, setCurrentServing] = useState(null);
  
  const [loadingApp, setLoadingApp] = useState(false);
  const [loadingQueue, setLoadingQueue] = useState(false);

  // Batch selection
  const [selectedRowKeys, setSelectedRowKeys] = useState([]);

  // Fetch today's appointments (to check-in)
  const fetchTodayAppointments = useCallback(async () => {
    setLoadingApp(true);
    try {
      const todayStr = dayjs().format('YYYY-MM-DD');
      const data = await appointmentApi.getAppointmentsByDate(todayStr);
      // Filter out completed, cancelled, or already checked_in if they already have tickets
      // But actually, we want appointments that are CONFIRMED or PENDING to check-in
      const toCheckIn = Array.isArray(data)
        ? data.filter(app => app.status === 'CONFIRMED' || app.status === 'PENDING')
        : [];
      setAppointments(toCheckIn);
    } catch (err) {
      console.error('Failed to load today appointments', err);
    } finally {
      setLoadingApp(false);
    }
  }, []);

  // Fetch selected doctor's queue status
  const fetchDoctorQueue = useCallback(async () => {
    if (!selectedDoctorId) {
      setDoctorQueue([]);
      setCurrentServing(null);
      return;
    }
    setLoadingQueue(true);
    try {
      const [queueRes, servingRes] = await Promise.all([
        queueApi.getQueueByDoctor(selectedDoctorId),
        queueApi.getCurrentServing(selectedDoctorId)
      ]);
      setDoctorQueue(Array.isArray(queueRes) ? queueRes : []);
      setCurrentServing(servingRes);
    } catch (err) {
      console.error('Failed to load doctor queue', err);
    } finally {
      setLoadingQueue(false);
    }
  }, [selectedDoctorId]);

  // Load metadata
  const fetchDoctors = useCallback(async () => {
    try {
      const data = await doctorApi.getAllDoctors();
      setDoctors(Array.isArray(data) ? data : []);
      if (data.length > 0) {
        setSelectedDoctorId(data[0].id);
      }
    } catch (err) {
      console.error('Failed to load doctors', err);
    }
  }, []);

  useEffect(() => {
    fetchDoctors();
    fetchTodayAppointments();
  }, [fetchDoctors, fetchTodayAppointments]);

  useEffect(() => {
    fetchDoctorQueue();
  }, [selectedDoctorId, fetchDoctorQueue]);

  // Perform single check-in & create ticket
  const handleCheckIn = async (appointmentId) => {
    try {
      // 1. Update status to CHECKED_IN in appointment service
      await appointmentApi.updateStatus(appointmentId, 'CHECKED_IN');
      
      // 2. Create ticket in queue service
      const ticket = await queueApi.createTicket(appointmentId);

      notification.success({
        message: 'Tiếp đón thành công',
        description: (
          <div>
            Đã check-in lịch hẹn và cấp số thứ tự: 
            <Text strong style={{ fontSize: '1.1rem', color: 'var(--primary-color)', marginLeft: 6 }}>
              {ticket.ticketNumber}
            </Text> (Cấp ưu tiên: {ticket.priorityLabel})
          </div>
        )
      });

      fetchTodayAppointments();
      fetchDoctorQueue();
    } catch (err) {
      notification.error({
        message: 'Lỗi tiếp đón',
        description: err.response?.data?.message || 'Không thể tạo số thứ tự khám.'
      });
    }
  };

  // Perform batch check-in
  const handleBatchCheckIn = async () => {
    if (selectedRowKeys.length === 0) return;
    
    let successCount = 0;
    let failCount = 0;

    for (const appId of selectedRowKeys) {
      try {
        await appointmentApi.updateStatus(appId, 'CHECKED_IN');
        await queueApi.createTicket(appId);
        successCount++;
      } catch (err) {
        console.error(`Batch check-in failed for appointmentId=${appId}`, err);
        failCount++;
      }
    }

    notification.info({
      message: 'Kết quả check-in hàng loạt',
      description: `Đã check-in thành công ${successCount} lịch hẹn. Thất bại: ${failCount}.`
    });

    setSelectedRowKeys([]);
    fetchTodayAppointments();
    fetchDoctorQueue();
  };

  // Call Next Ticket
  const handleCallNext = async () => {
    if (!selectedDoctorId) return;
    try {
      const next = await queueApi.callNext(selectedDoctorId);
      notification.success({
        message: 'Đã gọi số tiếp theo',
        description: `Đã phát tín hiệu gọi số ${next.ticketNumber} vào phòng khám.`
      });
      fetchDoctorQueue();
    } catch (err) {
      notification.error({
        message: 'Không thể gọi số',
        description: err.response?.data?.message || 'Có lỗi xảy ra hoặc hàng đợi đang trống.'
      });
    }
  };

  // Skip Ticket
  const handleSkip = async (ticketId) => {
    try {
      await queueApi.skipTicket(ticketId, selectedDoctorId);
      notification.warning({
        message: 'Bỏ qua số lượt',
        description: 'Đã cập nhật trạng thái bỏ qua lượt khám.'
      });
      fetchDoctorQueue();
    } catch (err) {
      notification.error({
        message: 'Lỗi xử lý',
        description: err.response?.data?.message || 'Không thể bỏ qua lượt khám.'
      });
    }
  };

  // Checkbox row selection logic
  const onSelectChange = (newSelectedRowKeys) => {
    setSelectedRowKeys(newSelectedRowKeys);
  };

  const rowSelection = {
    selectedRowKeys,
    onChange: onSelectChange,
  };

  const appColumns = [
    {
      title: 'Mã lịch',
      dataIndex: 'appointmentCode',
      key: 'appointmentCode',
      render: (code) => <Text strong className="code-text">{code}</Text>,
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      render: (name, record) => (
        <Space>
          <Avatar icon={<UserOutlined />} className="pat-avt-rec" />
          <div>
            <div><Text strong>{name}</Text></div>
            <Text type="secondary" style={{ fontSize: '0.8rem' }}>SĐT: {record.patientPhone || 'N/A'}</Text>
          </div>
        </Space>
      ),
    },
    {
      title: 'Giờ hẹn',
      dataIndex: 'slotTime',
      key: 'slotTime',
      render: (time) => <Text><ClockCircleOutlined /> {time.substring(0, 5)}</Text>,
    },
    {
      title: 'Lý do',
      dataIndex: 'reason',
      ellipsis: true,
    },
    {
      title: 'Thao tác tiếp đón',
      key: 'action',
      render: (_, record) => (
        <Button
          type="primary"
          size="small"
          icon={<UserAddOutlined />}
          onClick={() => handleCheckIn(record.id)}
          className="reception-action-btn"
        >
          Check-in & Cấp số
        </Button>
      ),
    },
  ];

  const queueColumns = [
    {
      title: 'STT / Vé',
      dataIndex: 'ticketNumber',
      key: 'ticketNumber',
      render: (num) => <Tag color="blue" style={{ fontSize: '1rem', padding: '4px 8px' }}>{num}</Tag>,
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      render: (name) => <Text strong>{name}</Text>,
    },
    {
      title: 'Độ ưu tiên',
      dataIndex: 'priorityLabel',
      key: 'priorityLabel',
      render: (label, record) => {
        let color = 'default';
        if (record.priority === 1) color = 'red';
        else if (record.priority === 2) color = 'orange';
        else if (record.priority === 3) color = 'blue';
        return <Tag color={color}>{label}</Tag>;
      },
    },
    {
      title: 'Trạng thái',
      dataIndex: 'queueStatus',
      key: 'queueStatus',
      render: (status, record) => {
        let color = 'default';
        if (status === 'WAITING') color = 'orange';
        else if (status === 'CALLED') color = 'green';
        else if (status === 'IN_PROGRESS') color = 'processing';
        return <Badge status={color === 'orange' ? 'warning' : 'success'} text={record.queueStatusDisplay || status} />;
      },
    },
    {
      title: 'Thao tác',
      key: 'action',
      render: (_, record) => {
        const canSkip = record.queueStatus === 'WAITING' || record.queueStatus === 'CALLED';
        return canSkip ? (
          <Popconfirm
            title="Xác nhận bỏ qua bệnh nhân này?"
            onConfirm={() => handleSkip(record.id)}
            okText="Đồng ý"
            cancelText="Hủy"
            okButtonProps={{ danger: true }}
          >
            <Button type="link" danger icon={<StopOutlined />}>
              Bỏ qua
            </Button>
          </Popconfirm>
        ) : (
          <Text type="secondary">-</Text>
        );
      },
    },
  ];

  return (
    <div className="receptionist-queue-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Điều phối hàng đợi & tiếp đón</Title>
          <Text type="secondary">Thực hiện check-in cấp số thứ tự khám cho lịch hẹn và điều phối thứ tự gọi khám của phòng bác sĩ.</Text>
        </div>
      </div>

      <Row gutter={[24, 24]}>
        {/* Left Column: Today Appointments Waiting for Check-in */}
        <Col xs={24} lg={14}>
          <Card 
            className="glass-panel table-card shadow-sm"
            title={
              <Space>
                <TeamOutlined />
                <span className="card-title">Danh sách chờ tiếp đón trong ngày</span>
              </Space>
            }
            extra={
              <Space>
                {selectedRowKeys.length > 0 && (
                  <Button 
                    type="primary" 
                    onClick={handleBatchCheckIn}
                    className="batch-btn"
                  >
                    Check-in hàng loạt ({selectedRowKeys.length})
                  </Button>
                )}
                <Button icon={<ReloadOutlined />} onClick={fetchTodayAppointments} />
              </Space>
            }
          >
            <Table
              rowSelection={rowSelection}
              columns={appColumns}
              dataSource={appointments}
              rowKey="id"
              loading={loadingApp}
              locale={{ emptyText: <Empty description="Không có lịch khám nào đang chờ tiếp đón hôm nay." /> }}
              pagination={{ pageSize: 6 }}
            />
          </Card>
        </Col>

        {/* Right Column: Doctor's Live Queue Control */}
        <Col xs={24} lg={10}>
          <Card
            className="glass-panel table-card shadow-sm"
            title={
              <Space>
                <CalendarOutlined />
                <span className="card-title">Bảng điều phối phòng khám</span>
              </Space>
            }
          >
            <div style={{ marginBottom: 16 }}>
              <div><Text strong>Chọn phòng khám / Bác sĩ</Text></div>
              <Select
                style={{ width: '100%', marginTop: 8 }}
                value={selectedDoctorId}
                onChange={(val) => setSelectedDoctorId(val)}
                showSearch
                optionFilterProp="children"
              >
                {doctors.map(doc => (
                  <Option key={doc.id} value={doc.id}>{doc.fullName} ({doc.specialty})</Option>
                ))}
              </Select>
            </div>

            {/* Current Serving Box */}
            <div className="current-serving-box">
              <div className="serving-label">ĐANG PHỤC VỤ / ĐANG GỌI</div>
              {currentServing ? (
                <div className="serving-content">
                  <div className="serving-ticket">{currentServing.ticketNumber}</div>
                  <div className="serving-patient">Bệnh nhân: <Text strong>{currentServing.patientName}</Text></div>
                  <Tag color={currentServing.queueStatus === 'IN_PROGRESS' ? 'green' : 'blue'}>
                    {currentServing.queueStatusDisplay}
                  </Tag>
                </div>
              ) : (
                <div className="serving-empty">
                  Không có số thứ tự nào đang được gọi/khám.
                </div>
              )}

              <div style={{ marginTop: 16 }}>
                <Button
                  type="primary"
                  size="large"
                  onClick={handleCallNext}
                  style={{ width: '100%', height: '48px', fontWeight: 700 }}
                  className="call-next-btn"
                >
                  Gọi bệnh nhân tiếp theo (Call Next)
                </Button>
              </div>
            </div>

            {/* Doctor's Queue List */}
            <div style={{ marginTop: 24 }}>
              <div style={{ marginBottom: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <Text strong>Danh sách hàng đợi chờ khám ({doctorQueue.length} người)</Text>
                <Button type="link" icon={<ReloadOutlined />} onClick={fetchDoctorQueue} />
              </div>
              
              <Table
                columns={queueColumns}
                dataSource={doctorQueue}
                rowKey="id"
                loading={loadingQueue}
                pagination={false}
                size="small"
                locale={{ emptyText: <Empty description="Hàng đợi của bác sĩ hiện đang trống." /> }}
              />
            </div>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default ReceptionistQueue;
