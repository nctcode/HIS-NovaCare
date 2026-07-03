import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Button, Modal, Descriptions, Space, Typography, Empty, message, Alert } from 'antd';
import { FileSearchOutlined, DownloadOutlined, FileImageOutlined, CheckCircleOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { risApi } from '../../../api/risApi';
import { useAuth } from '../../../context/AuthContext';

const { Title, Text, Paragraph } = Typography;

const PatientRisResults = () => {
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [modalVisible, setModalVisible] = useState(false);

  useEffect(() => {
    if (user?.profileId) {
      fetchPatientRisResults();
    }
  }, [user]);

  const fetchPatientRisResults = async () => {
    setLoading(true);
    try {
      const list = await risApi.getOrdersByPatient(user.profileId);
      setOrders(list);
    } catch (error) {
      message.error('Không thể lấy lịch sử chẩn đoán hình ảnh của bạn');
    } finally {
      setLoading(false);
    }
  };

  const handleViewReport = async (orderId) => {
    setLoading(true);
    try {
      const details = await risApi.getOrderById(orderId);
      setSelectedOrder(details);
      setModalVisible(true);
    } catch (error) {
      message.error('Không thể lấy chi tiết báo cáo kết quả');
    } finally {
      setLoading(false);
    }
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
      COMPLETED: { color: 'green', text: 'Đã có kết quả' },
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
      render: (code) => <Text strong>{code}</Text>
    },
    {
      title: 'Phương pháp chụp',
      dataIndex: 'modalityName',
      key: 'modalityName'
    },
    {
      title: 'Bộ phận cơ thể',
      dataIndex: 'bodyPart',
      key: 'bodyPart',
      render: (part) => part || 'N/A'
    },
    {
      title: 'Thời gian chỉ định',
      dataIndex: 'orderedAt',
      key: 'orderedAt',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Độ ưu tiên',
      dataIndex: 'priority',
      key: 'priority',
      render: (p) => getPriorityTag(p)
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      render: (s) => getStatusTag(s)
    },
    {
      title: 'Thao tác',
      key: 'action',
      render: (_, record) => {
        if (record.status === 'COMPLETED') {
          return (
            <Button 
              size="small" 
              type="primary" 
              icon={<FileSearchOutlined />} 
              onClick={() => handleViewReport(record.id)}
            >
              Xem kết quả
            </Button>
          );
        }
        return <Text type="secondary" style={{ fontSize: '0.85rem' }}>Chưa có kết quả</Text>;
      }
    }
  ];

  return (
    <div className="patient-ris-results" style={{ padding: '24px' }}>
      <div className="page-header" style={{ marginBottom: 24 }}>
        <Title level={2} style={{ margin: 0 }}>Lịch sử Chẩn đoán Hình ảnh của tôi</Title>
        <span style={{ color: '#666' }}>Xem lại danh sách và chi tiết kết quả chụp phim X-Quang, CT, MRI, Siêu âm từ phòng chuyên môn.</span>
      </div>

      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={orders} 
          rowKey="id"
          loading={loading && !modalVisible}
          locale={{ emptyText: <Empty description="Bạn chưa có yêu cầu chẩn đoán hình ảnh nào." /> }}
        />
      </Card>

      {/* View Report Detail Modal */}
      <Modal
        title={
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <FileImageOutlined style={{ color: 'var(--primary-color)' }} />
            <span>Chi tiết kết quả Chẩn đoán Hình ảnh</span>
          </div>
        }
        visible={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={[
          <Button key="close" onClick={() => setModalVisible(false)}>Đóng</Button>,
          selectedOrder?.study && (
            <Button 
              key="download" 
              type="primary" 
              icon={<DownloadOutlined />}
              onClick={() => message.info('Đang tải tệp DICOM nguyên bản...')}
            >
              Tải tệp ảnh gốc (.dcm)
            </Button>
          )
        ]}
        width={750}
        destroyOnClose
      >
        {selectedOrder && (
          <div>
            {selectedOrder.report?.isUrgent && (
              <Alert
                message="CẢNH BÁO: KẾT QUẢ KHẨN CẤP"
                description="Hồ sơ chụp chiếu được đánh dấu khẩn. Vui lòng mang phiếu kết quả này đến gặp bác sĩ điều trị của bạn ngay lập tức!"
                type="warning"
                showIcon
                icon={<ExclamationCircleOutlined />}
                style={{ marginBottom: 16 }}
              />
            )}

            <Descriptions bordered size="small" column={2} style={{ marginBottom: 20 }}>
              <Descriptions.Item label="Mã chỉ định">{selectedOrder.orderCode}</Descriptions.Item>
              <Descriptions.Item label="Thời gian thực hiện">{dayjs(selectedOrder.performedAt).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
              <Descriptions.Item label="Bác sĩ chỉ định">{selectedOrder.doctorName}</Descriptions.Item>
              <Descriptions.Item label="Bác sĩ đọc kết quả">{selectedOrder.report?.radiologistName || 'BS CĐHA'}</Descriptions.Item>
              <Descriptions.Item label="Phương thức">{selectedOrder.modalityName}</Descriptions.Item>
              <Descriptions.Item label="Vùng chụp">{selectedOrder.bodyPart || 'N/A'}</Descriptions.Item>
            </Descriptions>

            <div style={{ backgroundColor: '#fafafa', padding: '16px', borderRadius: '8px', marginBottom: 20 }}>
              <Title level={5}>Mô tả hình ảnh (Findings):</Title>
              <Paragraph style={{ whiteSpace: 'pre-wrap' }}>
                {selectedOrder.report?.findings || 'Không có mô tả.'}
              </Paragraph>

              <Divider style={{ margin: '12px 0' }} />

              <Title level={5}>Kết luận (Impression):</Title>
              <Paragraph style={{ whiteSpace: 'pre-wrap', fontWeight: 'bold', fontSize: '1.05rem', color: '#1f1f1f' }}>
                {selectedOrder.report?.impression || 'Không có kết luận.'}
              </Paragraph>

              {selectedOrder.report?.recommendations && (
                <>
                  <Divider style={{ margin: '12px 0' }} />
                  <Title level={5}>Đề nghị điều trị / Kiến nghị:</Title>
                  <Paragraph style={{ whiteSpace: 'pre-wrap', fontStyle: 'italic' }}>
                    {selectedOrder.report.recommendations}
                  </Paragraph>
                </>
              )}
            </div>

            {selectedOrder.study && (
              <Descriptions title="Thông tin kỹ thuật số (PACS)" size="small" column={2} bordered>
                <Descriptions.Item label="Study UID" span={2}><Text style={{ fontSize: '0.8rem', fontFamily: 'monospace' }}>{selectedOrder.study.studyUid}</Text></Descriptions.Item>
                <Descriptions.Item label="Số lượng ảnh chuỗi">{selectedOrder.study.imageCount} ảnh ({selectedOrder.study.seriesCount} chuỗi)</Descriptions.Item>
                <Descriptions.Item label="Dung lượng phim">{(selectedOrder.study.storageSize / (1024 * 1024)).toFixed(2)} MB</Descriptions.Item>
                <Descriptions.Item label="Trạm thu nhận PACS">{selectedOrder.study.pacsUid}</Descriptions.Item>
                <Descriptions.Item label="Đường dẫn lưu trữ">{selectedOrder.study.dicomPath}</Descriptions.Item>
              </Descriptions>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PatientRisResults;
