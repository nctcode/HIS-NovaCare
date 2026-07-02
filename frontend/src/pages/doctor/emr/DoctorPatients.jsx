import React, { useState, useEffect, useCallback } from 'react';
import {
  Card, Table, Input, Button, Drawer, Space, Typography, 
  Empty, Avatar, Tag, Timeline, Descriptions, notification, Row, Col
} from 'antd';
import {
  SearchOutlined, UserOutlined, FileTextOutlined, CalendarOutlined, 
  HistoryOutlined, HeartOutlined, MedicineBoxOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { useAuth } from '../../../context/AuthContext';
import { emrApi } from '../../../api/emrApi';
import './DoctorPatients.css';

const { Title, Text } = Typography;

const DoctorPatients = () => {
  const { user } = useAuth();
  const doctorId = user?.profileId;

  const [encounters, setEncounters] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  
  // Drawer state for patient clinical history
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [selectedPatient, setSelectedPatient] = useState(null);
  const [patientHistory, setPatientHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(false);

  // Detail modal state for specific encounter
  const [encounterDetailOpen, setEncounterDetailOpen] = useState(false);
  const [selectedEncounter, setSelectedEncounter] = useState(null);

  // Fetch all encounters matching doctorId to list patients
  const fetchDoctorEncounters = useCallback(async () => {
    if (!doctorId) return;
    setLoading(true);
    try {
      const data = await emrApi.getDoctorEncounters(doctorId);
      setEncounters(Array.isArray(data) ? data : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải danh sách bệnh án',
        description: 'Không thể kết nối danh sách bệnh án đã khám của bạn.'
      });
    } finally {
      setLoading(false);
    }
  }, [doctorId]);

  useEffect(() => {
    fetchDoctorEncounters();
  }, [fetchDoctorEncounters]);

  // Group encounters by unique patients
  const getUniquePatients = () => {
    const patientMap = new Map();
    encounters.forEach(enc => {
      if (!patientMap.has(enc.patientId)) {
        patientMap.set(enc.patientId, {
          patientId: enc.patientId,
          patientName: enc.patientName || 'Không có tên',
          patientPhone: enc.patientPhone || 'N/A',
          patientAge: enc.patientAge || 'N/A',
          patientGender: enc.patientGender || 'N/A',
          lastVisit: enc.encounterDate,
          encounterCount: 1
        });
      } else {
        const existing = patientMap.get(enc.patientId);
        existing.encounterCount += 1;
        if (dayjs(enc.encounterDate).isAfter(dayjs(existing.lastVisit))) {
          existing.lastVisit = enc.encounterDate;
        }
      }
    });

    const list = Array.from(patientMap.values());
    if (!searchQuery) return list;
    
    return list.filter(p => 
      p.patientName.toLowerCase().includes(searchQuery.toLowerCase()) || 
      p.patientPhone.includes(searchQuery)
    );
  };

  const handleOpenHistory = async (patient) => {
    setSelectedPatient(patient);
    setDrawerOpen(true);
    setHistoryLoading(true);
    try {
      const history = await emrApi.getPatientEncounters(patient.patientId);
      setPatientHistory(Array.isArray(history) ? history : []);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải lịch sử khám',
        description: 'Không thể tải lịch sử bệnh án.'
      });
    } finally {
      setHistoryLoading(false);
    }
  };

  const handleOpenEncounterDetail = async (encounterId) => {
    try {
      const detail = await emrApi.getEncounterById(encounterId);
      setSelectedEncounter(detail);
      setEncounterDetailOpen(true);
    } catch (err) {
      notification.error({
        message: 'Lỗi tải chi tiết bệnh án',
        description: 'Không thể kết nối chi tiết hồ sơ bệnh án.'
      });
    }
  };

  const patientColumns = [
    {
      title: 'Bệnh nhân',
      key: 'patient',
      render: (_, record) => (
        <Space>
          <Avatar icon={<UserOutlined />} style={{ backgroundColor: 'var(--primary-color)' }} />
          <div>
            <Text strong style={{ fontSize: '1rem' }}>{record.patientName}</Text>
            <div><Text type="secondary" style={{ fontSize: '0.8rem' }}>SĐT: {record.patientPhone}</Text></div>
          </div>
        </Space>
      )
    },
    {
      title: 'Giới tính',
      dataIndex: 'patientGender',
      key: 'patientGender',
      render: (gender) => <Tag color={gender === 'Nam' ? 'blue' : 'pink'}>{gender}</Tag>
    },
    {
      title: 'Tuổi',
      dataIndex: 'patientAge',
      key: 'patientAge',
    },
    {
      title: 'Số lần đã khám',
      dataIndex: 'encounterCount',
      key: 'encounterCount',
      render: (count) => <Tag color="cyan">{count} lần</Tag>
    },
    {
      title: 'Lần khám cuối',
      dataIndex: 'lastVisit',
      key: 'lastVisit',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    },
    {
      title: 'Thao tác',
      key: 'action',
      render: (_, record) => (
        <Button 
          type="primary" 
          icon={<HistoryOutlined />} 
          onClick={() => handleOpenHistory(record)}
        >
          Lịch sử bệnh án
        </Button>
      )
    }
  ];

  return (
    <div className="doctor-patients-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Hồ sơ bệnh án điện tử (EMR)</Title>
          <Text type="secondary">Tra cứu danh sách bệnh nhân đã khám điều trị và xem lại toàn bộ lịch sử bệnh án lâm sàng.</Text>
        </div>
      </div>

      <Card className="glass-panel search-card shadow-sm" style={{ marginBottom: 24 }}>
        <Input 
          placeholder="Tìm kiếm bệnh nhân theo tên hoặc số điện thoại..." 
          prefix={<SearchOutlined />} 
          size="large"
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          allowClear
        />
      </Card>

      <Card className="glass-panel table-card shadow-sm">
        <Table 
          columns={patientColumns} 
          dataSource={getUniquePatients()} 
          rowKey="patientId"
          loading={loading}
          locale={{ emptyText: <Empty description="Bạn chưa thực hiện khám cho bệnh nhân nào." /> }}
        />
      </Card>

      {/* Drawer for Patient Visit History */}
      <Drawer
        title={selectedPatient ? `Lịch sử khám: ${selectedPatient.patientName}` : 'Lịch sử khám'}
        placement="right"
        width={500}
        onClose={() => setDrawerOpen(false)}
        open={drawerOpen}
      >
        {historyLoading ? (
          <div style={{ textAlign: 'center', padding: '40px 0' }}>Đang tải lịch sử bệnh án...</div>
        ) : patientHistory.length > 0 ? (
          <Timeline mode="left" style={{ marginTop: 16 }}>
            {patientHistory.map(history => (
              <Timeline.Item 
                key={history.id}
                label={dayjs(history.encounterDate).format('DD/MM/YYYY')}
                color={history.status === 'COMPLETED' ? 'green' : 'orange'}
              >
                <Card 
                  size="small" 
                  className="history-timeline-card"
                  title={
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span>Mã: <Text copyable>{history.encounterNumber}</Text></span>
                      <Tag color={history.status === 'COMPLETED' ? 'green' : 'orange'}>
                        {history.status}
                      </Tag>
                    </div>
                  }
                  style={{ cursor: 'pointer' }}
                  onClick={() => handleOpenEncounterDetail(history.id)}
                >
                  <p><strong>Lý do:</strong> {history.chiefComplaint || 'Không có'}</p>
                  <p>
                    <strong>Chẩn đoán:</strong>{' '}
                    {history.diagnoses && history.diagnoses.length > 0
                      ? history.diagnoses.find(d => d.isPrimary)?.diagnosisName || history.diagnoses[0].diagnosisName
                      : 'Chưa có chẩn đoán'}
                  </p>
                </Card>
              </Timeline.Item>
            ))}
          </Timeline>
        ) : (
          <Empty description="Không tìm thấy lịch sử khám bệnh án." />
        )}
      </Drawer>

      {/* Drawer for Detailed Single Encounter Visit */}
      <Drawer
        title={selectedEncounter ? `Chi tiết bệnh án: ${selectedEncounter.encounterNumber}` : 'Chi tiết bệnh án'}
        placement="right"
        width={600}
        onClose={() => setEncounterDetailOpen(false)}
        open={encounterDetailOpen}
      >
        {selectedEncounter && (
          <Space direction="vertical" size="large" style={{ width: '100%' }}>
            <Descriptions bordered column={1} size="small" title="Thông tin chung">
              <Descriptions.Item label="Bệnh nhân">{selectedEncounter.patientName}</Descriptions.Item>
              <Descriptions.Item label="Giới tính">{selectedEncounter.patientGender}</Descriptions.Item>
              <Descriptions.Item label="Tuổi">{selectedEncounter.patientAge}</Descriptions.Item>
              <Descriptions.Item label="Bác sĩ khám">{selectedEncounter.doctorName}</Descriptions.Item>
              <Descriptions.Item label="Thời gian">{dayjs(selectedEncounter.encounterDate).format('DD/MM/YYYY HH:mm')}</Descriptions.Item>
            </Descriptions>

            {selectedEncounter.vitalSigns && selectedEncounter.vitalSigns.length > 0 && (
              <div>
                <Title level={5}><HeartOutlined /> Chỉ số sinh tồn (Vital Signs)</Title>
                <Descriptions bordered column={2} size="small">
                  <Descriptions.Item label="Chiều cao">{selectedEncounter.vitalSigns[0].heightCm} cm</Descriptions.Item>
                  <Descriptions.Item label="Cân nặng">{selectedEncounter.vitalSigns[0].weightKg} kg</Descriptions.Item>
                  <Descriptions.Item label="BMI">{selectedEncounter.vitalSigns[0].bmi}</Descriptions.Item>
                  <Descriptions.Item label="Nhiệt độ">{selectedEncounter.vitalSigns[0].temperature} °C</Descriptions.Item>
                  <Descriptions.Item label="Mạch">{selectedEncounter.vitalSigns[0].pulse} lần/phút</Descriptions.Item>
                  <Descriptions.Item label="Nhịp thở">{selectedEncounter.vitalSigns[0].respiratoryRate} lần/phút</Descriptions.Item>
                  <Descriptions.Item label="Huyết áp">
                    {selectedEncounter.vitalSigns[0].systolicBp}/{selectedEncounter.vitalSigns[0].diastolicBp} mmHg
                  </Descriptions.Item>
                </Descriptions>
              </div>
            )}

            <div>
              <Title level={5}><FileTextOutlined /> Ghi nhận lâm sàng</Title>
              <Descriptions bordered column={1} size="small">
                <Descriptions.Item label="Lý do khám">{selectedEncounter.chiefComplaint}</Descriptions.Item>
                <Descriptions.Item label="Bệnh sử hiện tại">{selectedEncounter.historyOfPresentIllness}</Descriptions.Item>
                <Descriptions.Item label="Tiền sử bệnh lý">{selectedEncounter.pastMedicalHistory}</Descriptions.Item>
              </Descriptions>
            </div>

            {selectedEncounter.diagnoses && selectedEncounter.diagnoses.length > 0 && (
              <div>
                <Title level={5}><MedicineBoxOutlined /> Chẩn đoán bệnh (ICD-10)</Title>
                <Table 
                  dataSource={selectedEncounter.diagnoses} 
                  rowKey="id" 
                  pagination={false}
                  size="small"
                  columns={[
                    {
                      title: 'Mã ICD-10',
                      dataIndex: 'icd10Code',
                      key: 'icd10Code',
                      render: (code) => <Tag color="blue">{code}</Tag>
                    },
                    {
                      title: 'Tên bệnh lý',
                      dataIndex: 'diagnosisName',
                      key: 'diagnosisName'
                    },
                    {
                      title: 'Phân loại',
                      dataIndex: 'isPrimary',
                      key: 'isPrimary',
                      render: (isPrimary) => isPrimary ? <Tag color="red">Chính</Tag> : <Tag>Phụ</Tag>
                    }
                  ]}
                />
              </div>
            )}

            {selectedEncounter.clinicalNotes && selectedEncounter.clinicalNotes.length > 0 && (
              <div>
                <Title level={5}><FileTextOutlined /> Ghi chú lâm sàng (SOAP)</Title>
                {selectedEncounter.clinicalNotes.map(note => (
                  <Card key={note.id} size="small" style={{ marginBottom: 8 }} title={<Tag>{note.noteType}</Tag>}>
                    <pre style={{ margin: 0, whiteSpace: 'pre-wrap', fontFamily: 'inherit' }}>{note.content}</pre>
                  </Card>
                ))}
              </div>
            )}
          </Space>
        )}
      </Drawer>
    </div>
  );
};

export default DoctorPatients;
