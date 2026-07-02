import React, { useState, useEffect, useCallback } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Row, Col, Typography, Empty, Tag, Badge, notification } from 'antd';
import { ClockCircleOutlined, SoundOutlined, LoadingOutlined } from '@ant-design/icons';
import { queueApi } from '../../../services/queueApi';
import { useQueueWebSocket } from '../../../hooks/useQueueWebSocket';
import './QueueDisplay.css';

const { Title, Text } = Typography;

const QueueDisplay = () => {
  const { doctorId } = useParams();

  const [currentServing, setCurrentServing] = useState(null);
  const [waitingQueue, setWaitingQueue] = useState([]);
  const [waitingCount, setWaitingCount] = useState(0);
  const [doctorName, setDoctorName] = useState('Phòng khám');
  const [loading, setLoading] = useState(true);

  // Fetch initial queue state publicly
  const fetchQueueState = useCallback(async () => {
    if (!doctorId) return;
    try {
      const data = await queueApi.getPublicQueueState(doctorId);
      setCurrentServing(data.currentServing);
      setWaitingQueue(Array.isArray(data.waitingQueue) ? data.waitingQueue : []);
      setWaitingCount(data.waitingCount || 0);

      // Extract doctor name from serving ticket if exists
      if (data.currentServing && data.currentServing.doctorName) {
        setDoctorName(data.currentServing.doctorName);
      } else if (data.waitingQueue && data.waitingQueue.length > 0 && data.waitingQueue[0].doctorName) {
        setDoctorName(data.waitingQueue[0].doctorName);
      }
    } catch (err) {
      console.error('Failed to load public queue state', err);
    } finally {
      setLoading(false);
    }
  }, [doctorId]);

  // Voice announcement simulation
  const speakCall = (ticketNumber, patientName) => {
    if ('speechSynthesis' in window) {
      // Clear queue first
      window.speechSynthesis.cancel();
      const text = `Xin mời bệnh nhân ${patientName}, số thứ tự ${ticketNumber}, vào phòng khám.`;
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.lang = 'vi-VN';
      utterance.rate = 0.85;
      window.speechSynthesis.speak(utterance);
    }
  };

  // Connect WebSocket publicly
  useQueueWebSocket(doctorId, useCallback((msg) => {
    console.log('[Kiosk WebSocket Callback] Real-time state update:', msg);
    fetchQueueState();

    // Trigger chime and voice synthesis if called status
    if (msg.status === 'CALLED') {
      speakCall(msg.ticketNumber, msg.patientName);
    }
  }, [fetchQueueState]));

  useEffect(() => {
    fetchQueueState();
  }, [fetchQueueState]);

  if (loading) {
    return (
      <div className="kiosk-loading">
        <LoadingOutlined style={{ fontSize: 48, color: 'var(--primary-color)' }} spin />
        <div style={{ marginTop: 16 }}><Text type="secondary">Đang tải trạng thái hàng đợi phòng khám...</Text></div>
      </div>
    );
  }

  return (
    <div className="kiosk-display-container">
      <div className="kiosk-header">
        <div className="header-logo">
          <h2>NovaCare HIS</h2>
          <div className="hospital-sub">Hệ Thống Bảng Gọi Số Thứ Tự Tự Động</div>
        </div>
        <div className="doctor-badge-info">
          <SoundOutlined /> <Text className="badge-doctor-title">{doctorName}</Text>
        </div>
      </div>

      <Row gutter={[24, 24]} className="kiosk-grid">
        {/* Left Card: Big Number Called */}
        <Col xs={24} md={12} className="kiosk-col-full">
          <Card className="kiosk-glass-card serving-kiosk-card">
            <div className="serving-kiosk-header">ĐANG KHÁM / MỜI VÀO PHÒNG</div>
            
            {currentServing ? (
              <div className="serving-kiosk-body">
                <div className="serving-pulse-number">{currentServing.ticketNumber}</div>
                <div className="serving-patient-name">{currentServing.patientName}</div>
                <div className="serving-status-kiosk">
                  <Badge status="processing" /> <Text strong>{currentServing.queueStatusDisplay}</Text>
                </div>
              </div>
            ) : (
              <div className="serving-kiosk-empty">
                <Empty description="Đang chờ gọi số tiếp theo..." />
              </div>
            )}
          </Card>
        </Col>

        {/* Right Card: Waiting Queue */}
        <Col xs={24} md={12} className="kiosk-col-full">
          <Card 
            className="kiosk-glass-card waiting-kiosk-card"
            title={
              <div className="waiting-kiosk-title">
                <span>DANH SÁCH CHUẨN BỊ VÀO KHÁM</span>
                <span className="waiting-badge">Chờ khám: {waitingCount}</span>
              </div>
            }
          >
            {waitingQueue.length > 0 ? (
              <div className="waiting-kiosk-list">
                {waitingQueue.map((ticket, index) => (
                  <div className={`waiting-kiosk-item ${index === 0 ? 'next-inline' : ''}`} key={ticket.id}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
                      <span className="kiosk-item-index">{index + 1}</span>
                      <span className="kiosk-item-ticket">{ticket.ticketNumber}</span>
                      <span className="kiosk-item-name">{ticket.patientName}</span>
                    </div>
                    {index === 0 && <Tag color="green" className="next-tag-kiosk">Kế tiếp</Tag>}
                  </div>
                ))}
              </div>
            ) : (
              <div className="waiting-kiosk-empty">
                <ClockCircleOutlined style={{ fontSize: 36, color: '#bfbfbf', marginBottom: 12 }} />
                <div>Không có bệnh nhân nào đang chờ ngoài phòng.</div>
              </div>
            )}
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default QueueDisplay;
