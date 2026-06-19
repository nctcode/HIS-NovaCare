import React, { useState, useEffect } from 'react';
import { Table, Button, Input, Modal, Form, DatePicker, Select, Space, Tag, message, Drawer, Timeline, Card, Row, Col } from 'antd';
import { PlusOutlined, SearchOutlined, EyeOutlined, UserOutlined, PhoneOutlined, IdcardOutlined, MedicineBoxOutlined } from '@ant-design/icons';
import axiosClient from '../../api/axiosClient';
import dayjs from 'dayjs';
import './PatientManagement.css';

const { Option } = Select;

const PatientManagement = () => {
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(false);
  const [searchText, setSearchText] = useState('');
  
  // States cho Modal Thêm bệnh nhân
  const [isAddModalVisible, setIsAddModalVisible] = useState(false);
  const [addForm] = Form.useForm();
  const [submitting, setSubmitting] = useState(false);

  // States cho Drawer Xem bệnh án (Timeline)
  const [isDrawerVisible, setIsDrawerVisible] = useState(false);
  const [selectedPatient, setSelectedPatient] = useState(null);
  const [encounters, setEncounters] = useState([]);
  const [loadingEncounters, setLoadingEncounters] = useState(false);

  useEffect(() => {
    fetchPatients();
  }, []);

  const fetchPatients = async (query = '') => {
    setLoading(true);
    try {
      const endpoint = query ? `/patients/search?query=${query}` : '/patients';
      const data = await axiosClient.get(endpoint);
      setPatients(data);
    } catch (error) {
      message.error('Không thể tải danh sách bệnh nhân');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (value) => {
    setSearchText(value);
    fetchPatients(value);
  };

  const handleAddPatient = async (values) => {
    setSubmitting(true);
    try {
      const payload = {
        ...values,
        dateOfBirth: values.dateOfBirth.format('YYYY-MM-DD'),
      };
      await axiosClient.post('/patients', payload);
      message.success('Thêm bệnh nhân thành công!');
      setIsAddModalVisible(false);
      addForm.resetFields();
      fetchPatients();
    } catch (error) {
      message.error(error.response?.data?.message || 'Có lỗi xảy ra khi thêm bệnh nhân');
    } finally {
      setSubmitting(false);
    }
  };

  const viewMedicalRecord = async (patient) => {
    setSelectedPatient(patient);
    setIsDrawerVisible(true);
    setLoadingEncounters(true);
    try {
      const data = await axiosClient.get(`/patients/${patient.id}/records`);
      setEncounters(data);
    } catch (error) {
      message.error('Không thể tải hồ sơ bệnh án');
    } finally {
      setLoadingEncounters(false);
    }
  };

  const columns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
    { title: 'Họ tên', dataIndex: 'fullName', key: 'fullName', render: text => <strong>{text}</strong> },
    { title: 'Giới tính', dataIndex: 'gender', key: 'gender', render: text => <Tag color={text === 'Nam' ? 'blue' : 'magenta'}>{text}</Tag> },
    { title: 'CCCD', dataIndex: 'cccd', key: 'cccd' },
    { title: 'SĐT', dataIndex: 'phone', key: 'phone' },
    { title: 'Nhóm máu', dataIndex: 'bloodType', key: 'bloodType', render: text => text ? <Tag color="red">{text}</Tag> : '-' },
    {
      title: 'Hành động',
      key: 'action',
      render: (_, record) => (
        <Button 
          type="primary" 
          icon={<EyeOutlined />} 
          size="small"
          onClick={() => viewMedicalRecord(record)}
        >
          Xem bệnh án
        </Button>
      ),
    },
  ];

  return (
    <div className="patient-management-container">
      <div className="page-header">
        <h2>Quản lý Bệnh nhân & Bệnh án</h2>
        <Space>
          <Input.Search
            placeholder="Tìm theo CCCD, SĐT, Tên..."
            onSearch={handleSearch}
            allowClear
            enterButton
            style={{ width: 300 }}
          />
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setIsAddModalVisible(true)}>
            Thêm Bệnh nhân
          </Button>
        </Space>
      </div>

      <Table 
        columns={columns} 
        dataSource={patients} 
        rowKey="id" 
        loading={loading}
        className="patient-table"
        pagination={{ pageSize: 10 }}
      />

      {/* Modal Thêm Bệnh nhân */}
      <Modal
        title={<h3><UserOutlined /> Đăng ký bệnh nhân mới</h3>}
        open={isAddModalVisible}
        onCancel={() => setIsAddModalVisible(false)}
        footer={null}
        width={700}
      >
        <Form form={addForm} layout="vertical" onFinish={handleAddPatient}>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="fullName" label="Họ và tên" rules={[{ required: true, message: 'Vui lòng nhập họ tên' }]}>
                <Input placeholder="Nguyễn Văn A" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="dateOfBirth" label="Ngày sinh" rules={[{ required: true, message: 'Vui lòng chọn ngày sinh' }]}>
                <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="cccd" label="CCCD/CMND" rules={[
                { required: true, message: 'Vui lòng nhập CCCD' },
                { pattern: /^[0-9]{9,12}$/, message: 'CCCD không hợp lệ (9-12 số)' }
              ]}>
                <Input prefix={<IdcardOutlined />} placeholder="Nhập CCCD" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="phone" label="Số điện thoại" rules={[
                { required: true, message: 'Vui lòng nhập SĐT' },
                { pattern: /^[0-9]{10,11}$/, message: 'SĐT không hợp lệ' }
              ]}>
                <Input prefix={<PhoneOutlined />} placeholder="Nhập SĐT" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="gender" label="Giới tính" rules={[{ required: true, message: 'Chọn giới tính' }]}>
                <Select placeholder="Chọn">
                  <Option value="Nam">Nam</Option>
                  <Option value="Nữ">Nữ</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="bloodType" label="Nhóm máu">
                <Select placeholder="Chọn (Tùy chọn)">
                  <Option value="A">A</Option>
                  <Option value="B">B</Option>
                  <Option value="AB">AB</Option>
                  <Option value="O">O</Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="bhyt" label="Mã BHYT">
                <Input placeholder="Mã BHYT (Tùy chọn)" />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item name="address" label="Địa chỉ">
                <Input placeholder="Nhập địa chỉ thường trú" />
              </Form.Item>
            </Col>
            <Col span={24}>
              <Form.Item name="emergencyContact" label="Người liên hệ khẩn cấp">
                <Input placeholder="Tên và SĐT người thân" />
              </Form.Item>
            </Col>
          </Row>
          <div style={{ textAlign: 'right', marginTop: 16 }}>
            <Space>
              <Button onClick={() => setIsAddModalVisible(false)}>Hủy</Button>
              <Button type="primary" htmlType="submit" loading={submitting}>Đăng ký</Button>
            </Space>
          </div>
        </Form>
      </Modal>

      {/* Drawer Xem Bệnh Án */}
      <Drawer
        title={
          selectedPatient ? (
            <div>
              <MedicineBoxOutlined style={{ marginRight: 8, color: '#1677ff' }} />
              Hồ sơ bệnh án: {selectedPatient.fullName}
            </div>
          ) : 'Hồ sơ bệnh án'
        }
        width={600}
        placement="right"
        onClose={() => setIsDrawerVisible(false)}
        open={isDrawerVisible}
      >
        {selectedPatient && (
          <div className="patient-info-summary">
            <Row gutter={[16, 16]}>
              <Col span={12}><strong>Tuổi:</strong> {dayjs().diff(dayjs(selectedPatient.dateOfBirth), 'year')} tuổi</Col>
              <Col span={12}><strong>Giới tính:</strong> {selectedPatient.gender}</Col>
              <Col span={12}><strong>CCCD:</strong> {selectedPatient.cccd}</Col>
              <Col span={12}><strong>SĐT:</strong> {selectedPatient.phone}</Col>
              <Col span={24}><strong>BHYT:</strong> {selectedPatient.bhyt || 'Không có'}</Col>
            </Row>
          </div>
        )}
        
        <h3 style={{ marginTop: 24, marginBottom: 16 }}>Lịch sử Lượt khám (Encounters)</h3>
        {loadingEncounters ? (
          <p>Đang tải dữ liệu...</p>
        ) : encounters.length === 0 ? (
          <p style={{ color: 'gray' }}>Bệnh nhân chưa có lượt khám nào.</p>
        ) : (
          <Timeline
            mode="left"
            items={encounters.map(enc => ({
              label: dayjs(enc.encounterTime).format('DD/MM/YYYY HH:mm'),
              children: (
                <Card size="small" className="encounter-card">
                  <p><strong>Lý do khám:</strong> {enc.reasonForVisit}</p>
                  <div className="vitals-row">
                    <Tag color="cyan">HA: {enc.bloodPressure || '-'}</Tag>
                    <Tag color="red">Nhịp tim: {enc.heartRate || '-'} bpm</Tag>
                    <Tag color="orange">Nhiệt độ: {enc.temperature || '-'} °C</Tag>
                    <Tag color="green">Cân nặng: {enc.weight || '-'} kg</Tag>
                  </div>
                  <div className="diagnosis-box">
                    <strong>Chẩn đoán:</strong> {enc.diagnosis} <br/>
                    {enc.icd10Code && <span className="icd-code">Mã ICD-10: {enc.icd10Code}</span>}
                  </div>
                  {enc.notes && <p><strong>Ghi chú:</strong> {enc.notes}</p>}
                </Card>
              ),
            }))}
          />
        )}
      </Drawer>
    </div>
  );
};

export default PatientManagement;
