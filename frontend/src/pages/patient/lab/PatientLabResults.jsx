import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Modal, Space, Button, Typography, message, Badge, Alert } from 'antd';
import { ExperimentOutlined, CheckCircleOutlined, InfoCircleOutlined, ExclamationCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { labApi } from '../../../api/labApi';

const { Title, Text, Paragraph } = Typography;

const PatientLabResults = () => {
  const [loading, setLoading] = useState(false);
  const [results, setResults] = useState([]);
  const [detailVisible, setDetailVisible] = useState(false);
  const [selectedResult, setSelectedResult] = useState(null);
  
  // Find current user's profile ID
  const currentUser = JSON.parse(localStorage.getItem('user') || '{}');
  const profileId = currentUser.profileId;

  useEffect(() => {
    if (profileId) {
      fetchPatientResults();
    } else {
      message.error('Không tìm thấy thông tin hồ sơ bệnh nhân. Hãy thử đăng nhập lại.');
    }
  }, [profileId]);

  const fetchPatientResults = async () => {
    setLoading(true);
    try {
      const list = await labApi.getLabOrdersByPatient(profileId);
      // Filter only COMPLETED to show patient cleanly
      const completed = list.filter(o => o.status === 'COMPLETED');
      setResults(completed);
    } catch (error) {
      message.error('Không thể tải lịch sử kết quả xét nghiệm');
    } finally {
      setLoading(false);
    }
  };

  const getAbnormalBadge = (res) => {
    if (!res.isAbnormal) {
      return <Tag color="success">Bình thường</Tag>;
    }
    if (res.abnormalFlag === 'CRITICAL') {
      return <Tag color="red" icon={<ExclamationCircleOutlined />}>Cấp cứu (CRITICAL)</Tag>;
    }
    if (res.abnormalFlag === 'HIGH') {
      return <Tag color="volcano">Cao (HIGH)</Tag>;
    }
    if (res.abnormalFlag === 'LOW') {
      return <Tag color="orange">Thấp (LOW)</Tag>;
    }
    return <Tag color="volcano">Bất thường</Tag>;
  };

  const columns = [
    {
      title: 'Ngày thực hiện',
      dataIndex: 'completedAt',
      key: 'completedAt',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm'),
      width: '20%'
    },
    {
      title: 'Mã xét nghiệm',
      dataIndex: 'orderCode',
      key: 'orderCode',
      width: '15%'
    },
    {
      title: 'Tên xét nghiệm',
      dataIndex: 'testName',
      key: 'testName',
      width: '30%',
      render: (name, record) => (
        <div>
          <span style={{ fontWeight: 'bold' }}>{name}</span>
          <br />
          <Text type="secondary" style={{ fontSize: '0.8rem' }}>Mã: {record.testCode}</Text>
        </div>
      )
    },
    {
      title: 'Kết quả',
      key: 'resultValue',
      width: '15%',
      render: (_, record) => {
        const val = record.result?.resultValue;
        const unit = record.result?.unit;
        const isAbnormal = record.result?.isAbnormal;
        return (
          <span style={{ 
            fontWeight: 'bold', 
            color: isAbnormal ? '#cf1322' : 'inherit',
            fontSize: '1.05rem'
          }}>
            {val} {unit}
          </span>
        );
      }
    },
    {
      title: 'Đánh giá',
      key: 'evaluation',
      width: '12%',
      render: (_, record) => record.result ? getAbnormalBadge(record.result) : null
    },
    {
      title: 'Chi tiết',
      key: 'detail',
      width: '8%',
      render: (_, record) => (
        <Button size="small" type="link" onClick={() => {
          setSelectedResult(record);
          setDetailVisible(true);
        }}>
          Xem
        </Button>
      )
    }
  ];

  return (
    <div className="patient-lab-results">
      <div className="page-header" style={{ marginBottom: 24 }}>
        <h2 style={{ margin: 0 }}>Lịch sử Kết quả Xét nghiệm</h2>
        <span style={{ color: '#666' }}>Danh sách các xét nghiệm cận lâm sàng của bạn được thực hiện tại bệnh viện.</span>
      </div>

      <Card className="glass-panel">
        <Table 
          columns={columns} 
          dataSource={results} 
          rowKey="id"
          loading={loading}
          pagination={{ pageSize: 10 }}
          locale={{ emptyText: 'Bạn chưa có kết quả xét nghiệm nào được hoàn thành.' }}
        />
      </Card>

      <Modal
        title="Chi tiết Kết quả Xét nghiệm"
        visible={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={[
          <Button key="close" type="primary" onClick={() => setDetailVisible(false)}>
            Đóng
          </Button>
        ]}
        destroyOnClose
        width={600}
      >
        {selectedResult && (
          <div>
            <div style={{ textAlign: 'center', marginBottom: 20 }}>
              <ExperimentOutlined style={{ fontSize: '3rem', color: '#1890ff', marginBottom: 8 }} />
              <Title level={4} style={{ margin: 0 }}>PHIẾU KẾT QUẢ XÉT NGHIỆM</Title>
              <Text type="secondary">Mã số: {selectedResult.orderCode}</Text>
            </div>

            {selectedResult.result?.isAbnormal && selectedResult.result?.abnormalFlag === 'CRITICAL' && (
              <Alert
                message="Cảnh báo chỉ số nguy cấp"
                description="Chỉ số xét nghiệm này nằm ngoài giới hạn an toàn nghiêm trọng. Vui lòng liên hệ bác sĩ điều trị hoặc cơ sở y tế gần nhất ngay lập tức để nhận tư vấn chuyên môn."
                type="error"
                showIcon
                style={{ marginBottom: 16 }}
              />
            )}

            <Card style={{ backgroundColor: '#fafafa', borderRadius: 8, marginBottom: 16 }} size="small">
              <Row gutter={[16, 8]}>
                <Col span={12}>
                  <Text type="secondary">Tên xét nghiệm:</Text>
                  <div><Text strong>{selectedResult.testName}</Text></div>
                </Col>
                <Col span={12}>
                  <Text type="secondary">Mã dịch vụ:</Text>
                  <div><Text strong>{selectedResult.testCode}</Text></div>
                </Col>
                <Col span={12}>
                  <Text type="secondary">Bác sĩ chỉ định:</Text>
                  <div><Text strong>{selectedResult.doctorName || 'Bác sĩ NovaCare'}</Text></div>
                </Col>
                <Col span={12}>
                  <Text type="secondary">Ngày hoàn thành:</Text>
                  <div><Text strong>{dayjs(selectedResult.completedAt).format('DD/MM/YYYY HH:mm')}</Text></div>
                </Col>
              </Row>
            </Card>

            <table style={{ width: '100%', borderCollapse: 'collapse', marginBottom: 20 }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd', textAlign: 'left', height: 35 }}>
                  <th>Chỉ số phân tích</th>
                  <th>Kết quả đo</th>
                  <th>Đơn vị</th>
                  <th>Giới hạn tham chiếu</th>
                  <th>Đánh giá</th>
                </tr>
              </thead>
              <tbody>
                <tr style={{ height: 50, borderBottom: '1px solid #eee' }}>
                  <td><Text strong>{selectedResult.testCode}</Text></td>
                  <td>
                    <span style={{ 
                      fontWeight: 'bold', 
                      fontSize: '1.1rem',
                      color: selectedResult.result?.isAbnormal ? '#cf1322' : 'inherit'
                    }}>
                      {selectedResult.result?.resultValue}
                    </span>
                  </td>
                  <td>{selectedResult.result?.unit}</td>
                  <td><Text type="secondary">{selectedResult.result?.referenceRange}</Text></td>
                  <td>{getAbnormalBadge(selectedResult.result)}</td>
                </tr>
              </tbody>
            </table>

            {selectedResult.result?.interpretedText && (
              <div style={{ marginTop: 16, backgroundColor: '#f0f5ff', padding: 12, borderRadius: 6 }}>
                <Text strong><InfoCircleOutlined /> Nhận định chuyên môn:</Text>
                <Paragraph style={{ marginTop: 4, marginBottom: 0 }}>
                  {selectedResult.result.interpretedText}
                </Paragraph>
              </div>
            )}

            <div style={{ marginTop: 24, textAlign: 'right' }}>
              <Text type="secondary" style={{ fontSize: '0.85rem' }}>Người phê duyệt kết quả:</Text>
              <div style={{ fontWeight: 'bold', marginTop: 4 }}>Kỹ thuật viên phòng LIS</div>
              <div style={{ fontStyle: 'italic', fontSize: '0.8rem', color: '#888' }}>
                Đã ký điện tử lúc {dayjs(selectedResult.completedAt).format('DD/MM/YYYY HH:mm')}
              </div>
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default PatientLabResults;
