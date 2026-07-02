import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Button, Space, Tag, Popconfirm,
  notification, Row, Col, Typography, Empty, Avatar, Badge
} from 'antd';
import {
  CheckCircleOutlined, UserOutlined, ClockCircleOutlined,
  PlayCircleOutlined, ReloadOutlined, SoundOutlined
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../../context/AuthContext';
import { queueApi } from '../../../services/queueApi';
import { useQueueWebSocket } from '../../../hooks/useQueueWebSocket';
import './DoctorQueue.css';

const { Title, Text } = Typography;

const DoctorQueue = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const doctorId = user?.profileId;

  const [queue, setQueue] = useState([]);
  const [currentServing, setCurrentServing] = useState(null);
  const [loading, setLoading] = useState(false);

  // Fetch local queue list
  const fetchQueue = useCallback(async () => {
    if (!doctorId) return;
    setLoading(true);
    try {
      const [queueRes, servingRes] = await Promise.all([
        queueApi.getQueueByDoctor(doctorId),
        queueApi.getCurrentServing(doctorId)
      ]);
      setQueue(Array.isArray(queueRes) ? queueRes : []);
      setCurrentServing(servingRes);
    } catch (err) {
      console.error('Failed to fetch doctor queue', err);
    } finally {
      setLoading(false);
    }
  }, [doctorId]);

  // Connect WebSocket for real-time queue updates!
  // Whenever receptionist adds a ticket, or calls next, we auto reload our list!
  useQueueWebSocket(doctorId, useCallback((msg) => {
    console.log('[WebSocket Callback] Queue updated:', msg);
    // Reload state
    fetchQueue();
    notification.info({
      message: 'Hàng đợi cập nhật',
      description: msg.message || 'Hàng đợi phòng khám của bạn vừa có sự thay đổi.',
      placement: 'bottomRight',
    });
  }, [fetchQueue]));

  useEffect(() => {
    fetchQueue();
  }, [fetchQueue]);

  // Start Exam (CALLED -> IN_PROGRESS)
  const handleStartExam = async (ticketId) => {
    try {
      await queueApi.startExam(ticketId);
      notification.success({
        message: 'Bắt đầu buổi khám',
        description: 'Bệnh nhân đã được chuyển vào phòng khám.'
      });
      fetchQueue();
    } catch (err) {
      notification.error({
        message: 'Lỗi bắt đầu khám',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    }
  };

  // Complete Exam (IN_PROGRESS -> COMPLETED)
  const handleCompleteExam = async (ticketId) => {
    try {
      await queueApi.completeTicket(ticketId);
      notification.success({
        message: 'Khám hoàn thành',
        description: 'Đã hoàn thành buổi khám và check-out bệnh nhân thành công.'
      });
      fetchQueue();
    } catch (err) {
      notification.error({
        message: 'Lỗi hoàn thành khám',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    }
  };

  // Skip Ticket (WAITING/CALLED -> SKIPPED)
  const handleSkipTicket = async (ticketId) => {
    if (!doctorId) return;
    try {
      await queueApi.skipTicket(ticketId, doctorId);
      notification.warning({
        message: 'Đã bỏ qua lượt',
        description: 'Lượt khám của bệnh nhân đã được bỏ qua.'
      });
      fetchQueue();
    } catch (err) {
      notification.error({
        message: 'Lỗi bỏ qua lượt',
        description: err.response?.data?.message || 'Có lỗi xảy ra.'
      });
    }
  };

  // Call Audio / Loudspeaker simulation
  const handleCallSpeaker = (ticketNumber, patientName) => {
    if ('speechSynthesis' in window) {
      const text = `Xin mời bệnh nhân ${patientName}, số thứ tự ${ticketNumber}, vào phòng khám bác sĩ.`;
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.lang = 'vi-VN';
      utterance.rate = 0.9; // Slightly slower speed for clearer voice
      window.speechSynthesis.speak(utterance);
      notification.success({
        message: 'Phát loa gọi số',
        description: `Đang phát loa gọi bệnh nhân: ${patientName}`,
        icon: <SoundOutlined style={{ color: 'var(--primary-color)' }} />
      });
    } else {
      notification.info({
        message: 'Phát âm thanh gọi số',
        description: 'Trình duyệt không hỗ trợ tổng hợp giọng nói.'
      });
    }
  };

  const renderStatus = (status, record) => {
    let color = 'default';
    switch (status) {
      case 'WAITING': color = 'orange'; break;
      case 'CALLED': color = 'blue'; break;
      case 'IN_PROGRESS': color = 'green'; break;
      default: color = 'default';
    }
    return <Tag color={color}>{record.queueStatusDisplay || status}</Tag>;
  };

  const columns = [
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
      render: renderStatus,
    },
    {
      title: 'Xử lý buổi khám',
      key: 'actions',
      render: (_, record) => {
        return (
          <Space>
            {record.queueStatus === 'CALLED' && (
              <>
                <Button
                  type="primary"
                  size="small"
                  icon={<PlayCircleOutlined />}
                  onClick={() => handleStartExam(record.id)}
                  className="start-exam-btn"
                >
                  Mời vào khám
                </Button>
                <Button
                  type="default"
                  size="small"
                  icon={<SoundOutlined />}
                  onClick={() => handleCallSpeaker(record.ticketNumber, record.patientName)}
                >
                  Gọi loa
                </Button>
              </>
            )}

            {record.queueStatus === 'IN_PROGRESS' && (
              <Button 
                type="primary" 
                size="small" 
                icon={<PlayCircleOutlined />} 
                onClick={() => navigate(`/doctor/examination?patientId=${record.patientId}&appointmentId=${record.appointmentId || ''}&ticketId=${record.id}`)}
              >
                Khám bệnh
              </Button>
            )}

            {record.queueStatus === 'WAITING' && (
              <Text type="secondary">Đang đợi...</Text>
            )}

            {(record.queueStatus === 'WAITING' || record.queueStatus === 'CALLED') && (
              <Popconfirm
                title="Bỏ qua lượt của bệnh nhân?"
                onConfirm={() => handleSkipTicket(record.id)}
                okText="Đồng ý"
                cancelText="Hủy"
                okButtonProps={{ danger: true }}
              >
                <Button type="link" danger>
                  Bỏ qua
                </Button>
              </Popconfirm>
            )}
          </Space>
        );
      },
    },
  ];

  return (
    <div className="doctor-queue-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Hàng đợi bệnh nhân khám bệnh</Title>
          <Text type="secondary">Theo dõi danh sách bệnh nhân đang đợi trước phòng, gọi số thứ tự và tiến hành phiên khám lâm sàng.</Text>
        </div>
      </div>

      <Row gutter={[24, 24]}>
        {/* Current serving ticket */}
        <Col xs={24} md={8}>
          <Card 
            className="glass-panel serving-status-card shadow-sm"
            title={<span style={{ fontWeight: 700 }}>Bệnh nhân đang khám</span>}
          >
            {currentServing ? (
              <div className="serving-card-content">
                <div className="pulse-serving-status">
                  <Badge status="processing" /> <Text strong>{currentServing.queueStatusDisplay}</Text>
                </div>
                <div className="serving-num">{currentServing.ticketNumber}</div>
                <div className="serving-name">{currentServing.patientName}</div>
                <div className="serving-desc">
                  Mức ưu tiên: <Tag color={currentServing.priority <= 2 ? 'red' : 'blue'}>{currentServing.priorityLabel}</Tag>
                </div>

                <div style={{ marginTop: 24, display: 'flex', gap: 8, width: '100%' }}>
                  <Button 
                    type="default" 
                    icon={<SoundOutlined />} 
                    style={{ flex: 1 }}
                    onClick={() => handleCallSpeaker(currentServing.ticketNumber, currentServing.patientName)}
                  >
                    Gọi lại loa
                  </Button>
                  {currentServing.queueStatus === 'CALLED' && (
                    <Button 
                      type="primary" 
                      style={{ flex: 1 }}
                      icon={<PlayCircleOutlined />}
                      onClick={() => handleStartExam(currentServing.id)}
                    >
                      Vào khám
                    </Button>
                  )}
                  {currentServing.queueStatus === 'IN_PROGRESS' && (
                    <Button 
                      type="primary" 
                      style={{ flex: 1 }}
                      icon={<PlayCircleOutlined />}
                      onClick={() => navigate(`/doctor/examination?patientId=${currentServing.patientId}&appointmentId=${currentServing.appointmentId || ''}&ticketId=${currentServing.id}`)}
                    >
                      Khám bệnh
                    </Button>
                  )}
                </div>
              </div>
            ) : (
              <div className="serving-card-empty">
                <Empty description="Không có bệnh nhân nào đang ở trong phòng khám." />
              </div>
            )}
          </Card>
        </Col>

        {/* Waiting queue list */}
        <Col xs={24} md={16}>
          <Card
            className="glass-panel table-card shadow-sm"
            title={
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', width: '100%' }}>
                <span>Danh sách chờ khám bệnh phòng của bạn</span>
                <Button type="link" icon={<ReloadOutlined />} onClick={fetchQueue}>Làm mới</Button>
              </div>
            }
          >
            <Table
              columns={columns}
              dataSource={queue}
              rowKey="id"
              loading={loading}
              locale={{ emptyText: <Empty description="Hàng đợi phòng khám hiện tại đang trống." /> }}
              pagination={false}
            />
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default DoctorQueue;
