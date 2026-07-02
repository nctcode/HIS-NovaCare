import React, { useState, useEffect, useCallback } from 'react';
import { Card, Table, Tag, Space, Typography, Empty, Button, Modal, Divider, Select, Form, Input, Row, Col, notification } from 'antd';
import { MedicineBoxOutlined, CalendarOutlined, EyeOutlined, SearchOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { prescriptionApi } from '../../../api/prescriptionApi';
import api from '../../../services/api';
import './DoctorPrescriptions.css';

const { Title, Text } = Typography;
const { Option } = Select;

const DoctorPrescriptions = () => {
  const { user } = useAuth();
  
  const [patients, setPatients] = useState([]);
  const [selectedPatientId, setSelectedPatientId] = useState(null);
  const [prescriptions, setPrescriptions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [selectedPresc, setSelectedPresc] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);

  // Fetch all patients to populate selector
  useEffect(() => {
    const fetchPatients = async () => {
      try {
        const data = await api.get('/patients');
        setPatients(Array.isArray(data) ? data : []);
      } catch (err) {
        console.error('Failed to load patients list', err);
      }
    };
    fetchPatients();
  }, []);

  const fetchPrescriptions = useCallback(async (pId) => {
    if (!pId) return;
    setLoading(true);
    try {
      const data = await prescriptionApi.getPrescriptionsByPatient(pId);
      setPrescriptions(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải đơn thuốc',
        description: 'Không thể lấy lịch sử đơn thuốc của bệnh nhân này.'
      });
    } finally {
      setLoading(false);
    }
  }, []);

  const handlePatientChange = (value) => {
    setSelectedPatientId(value);
    fetchPrescriptions(value);
  };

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
      title: 'Tổng cộng',
      dataIndex: 'totalAmount',
      key: 'totalAmount',
      render: (amount) => <Text strong>{amount?.toLocaleString('vi-VN')} đ</Text>
    },
    {
      title: 'Thao tác',
      key: 'actions',
      render: (_, record) => (
        <Button type="primary" size="small" icon={<EyeOutlined />} onClick={() => viewDetails(record)}>
          Xem chi tiết
        </Button>
      )
    }
  ];

  return (
    <div className="doctor-prescriptions-container">
      <div className="page-header">
        <Title level={3} className="page-title">Quản lý Đơn thuốc Điện tử</Title>
        <Text type="secondary">Tìm kiếm và kiểm tra lịch sử các đơn thuốc đã cấp phát cho bệnh nhân.</Text>
      </div>

      <Card className="glass-panel search-card" style={{ marginBottom: 24 }}>
        <Row gutter={16} align="middle">
          <Col xs={24} md={12}>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
              <Text strong>Chọn Bệnh nhân để xem lịch sử đơn thuốc:</Text>
              <Select
                showSearch
                placeholder="Chọn bệnh nhân..."
                optionFilterProp="children"
                onChange={handlePatientChange}
                style={{ width: '100%' }}
                filterOption={(input, option) =>
                  (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
                }
                options={patients.map(p => ({
                  value: p.id,
                  label: `${p.fullName} - SĐT: ${p.phone || 'N/A'}`
                }))}
              />
            </div>
          </Col>
        </Row>
      </Card>

      <Card className="glass-panel table-card shadow-sm">
        {selectedPatientId ? (
          <Table
            columns={columns}
            dataSource={prescriptions}
            rowKey="id"
            loading={loading}
            locale={{ emptyText: <Empty description="Bệnh nhân này chưa có đơn thuốc nào." /> }}
            pagination={{ pageSize: 8 }}
          />
        ) : (
          <Empty description="Vui lòng chọn một bệnh nhân ở trên để xem danh sách đơn thuốc." />
        )}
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
                <p><strong>Bệnh nhân:</strong> {selectedPresc.patientName}</p>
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

            <Divider>Danh sách thuốc kê đơn</Divider>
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
                <p><strong>Ghi chú dặn dò:</strong></p>
                <Card size="small" style={{ backgroundColor: '#fafafa' }}>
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

export default DoctorPrescriptions;
