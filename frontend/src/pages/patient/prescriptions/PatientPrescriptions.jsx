import React, { useState, useEffect, useCallback } from 'react';
import { Card, Table, Tag, Space, Typography, Empty, Button, Modal, Divider, List } from 'antd';
import { FileTextOutlined, MedicineBoxOutlined, CalendarOutlined, EyeOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { prescriptionApi } from '../../../api/prescriptionApi';
import './PatientPrescriptions.css';

const { Title, Text } = Typography;

const PatientPrescriptions = () => {
  const { user } = useAuth();
  const patientId = user?.profileId;

  const [prescriptions, setPrescriptions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedPresc, setSelectedPresc] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);

  const fetchPrescriptions = useCallback(async () => {
    if (!patientId) return;
    setLoading(true);
    try {
      const data = await prescriptionApi.getPrescriptionsByPatient(patientId);
      setPrescriptions(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Failed to fetch patient prescriptions', err);
    } finally {
      setLoading(false);
    }
  }, [patientId]);

  useEffect(() => {
    fetchPrescriptions();
  }, [fetchPrescriptions]);

  const viewDetails = (record) => {
    setSelectedPresc(record);
    setModalOpen(true);
  };

  const columns = [
    {
      title: 'Mã đơn thuốc',
      dataIndex: 'prescriptionNo',
      key: 'prescriptionNo',
      render: (text) => <Text strong style={{ color: '#1890ff' }}>{text}</Text>
    },
    {
      title: 'Bác sĩ kê đơn',
      dataIndex: 'doctorName',
      key: 'doctorName',
      render: (name) => <Text strong>{name}</Text>
    },
    {
      title: 'Ngày kê',
      dataIndex: 'issuedAt',
      key: 'issuedAt',
      render: (date) => <Text><CalendarOutlined /> {dayjs(date).format('DD/MM/YYYY HH:mm')}</Text>
    },
    {
      title: 'Trạng thái',
      dataIndex: 'status',
      key: 'status',
      render: (status) => {
        let color = 'default';
        switch (status) {
          case 'PENDING': color = 'orange'; break;
          case 'DISPENSED': color = 'green'; break;
          case 'PARTIALLY_DISPENSED': color = 'blue'; break;
          case 'CANCELLED': color = 'red'; break;
          default: color = 'default';
        }
        return <Tag color={color}>{status}</Tag>;
      }
    },
    {
      title: 'Tổng số tiền',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => <Text strong>{amount?.toLocaleString('vi-VN')} đ</Text>
    },
    {
      title: 'Thao tác',
      key: 'actions',
      render: (_, record) => (
        <Button type="primary" size="small" icon={<EyeOutlined />} onClick={() => viewDetails(record)}>
          Chi tiết
        </Button>
      )
    }
  ];

  return (
    <div className="patient-prescriptions-container">
      <div className="page-header">
        <Title level={3} className="page-title">Đơn thuốc của tôi</Title>
        <Text type="secondary">Xem lịch sử các đơn thuốc đã được kê từ các lần khám bệnh của bạn.</Text>
      </div>

      <Card className="glass-panel table-card shadow-sm">
        <Table
          columns={columns}
          dataSource={prescriptions}
          rowKey="id"
          loading={loading}
          locale={{ emptyText: <Empty description="Bạn chưa có đơn thuốc nào." /> }}
          pagination={{ pageSize: 8 }}
        />
      </Card>

      {/* Detail Modal */}
      <Modal
        title={
          <div className="modal-header-title">
            <MedicineBoxOutlined /> <span>Chi Tiết Đơn Thuốc {selectedPresc?.prescriptionNo}</span>
          </div>
        }
        open={modalOpen}
        onCancel={() => {
          setModalOpen(false);
          setSelectedPresc(null);
        }}
        footer={[
          <Button key="close" type="primary" onClick={() => setModalOpen(false)}>
            Đóng
          </Button>
        ]}
        width={700}
      >
        {selectedPresc && (
          <div className="presc-detail-content">
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16 }}>
              <div>
                <p><strong>Bác sĩ kê:</strong> {selectedPresc.doctorName}</p>
                <p><strong>Ngày kê:</strong> {dayjs(selectedPresc.issuedAt).format('DD/MM/YYYY HH:mm')}</p>
              </div>
              <div style={{ textAlign: 'right' }}>
                <p><strong>Trạng thái:</strong> <Tag color={
                  selectedPresc.status === 'PENDING' ? 'orange' :
                  selectedPresc.status === 'DISPENSED' ? 'green' :
                  selectedPresc.status === 'PARTIALLY_DISPENSED' ? 'blue' : 'red'
                }>{selectedPresc.status}</Tag></p>
                <p><strong>Tổng cộng:</strong> <Text strong style={{ fontSize: '1.1rem', color: '#ff4d4f' }}>{selectedPresc.totalAmount?.toLocaleString('vi-VN')} đ</Text></p>
              </div>
            </div>

            <Divider>Danh sách thuốc</Divider>
            <Table
              dataSource={selectedPresc.items}
              rowKey="id"
              pagination={false}
              size="small"
              columns={[
                { title: 'Tên thuốc', dataIndex: 'medicineName', key: 'medicineName' },
                { title: 'Liều lượng', dataIndex: 'dosage', key: 'dosage' },
                { title: 'Tần suất', dataIndex: 'frequency', key: 'frequency' },
                { title: 'Thời gian dùng', dataIndex: 'durationDays', key: 'durationDays', render: d => `${d} ngày` },
                { title: 'Số lượng', dataIndex: 'quantity', key: 'quantity', render: (q, record) => `${q} ${record.unit}` },
                { title: 'Đơn giá', dataIndex: 'unitPrice', key: 'unitPrice', render: p => `${p?.toLocaleString('vi-VN')} đ` },
                { title: 'Thành tiền', dataIndex: 'amount', key: 'amount', render: a => <Text strong>{a?.toLocaleString('vi-VN')} đ</Text> }
              ]}
            />

            {selectedPresc.notes && (
              <div style={{ marginTop: 16 }} className="presc-notes">
                <p><strong>Ghi chú của bác sĩ:</strong></p>
                <Card size="small" bg="light" style={{ backgroundColor: '#fafafa' }}>
                  <Text>{selectedPresc.notes}</Text>
                </Card>
              </div>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PatientPrescriptions;
