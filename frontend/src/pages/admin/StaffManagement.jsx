import React, { useState } from 'react';
import { Form, Input, Button, Select, DatePicker, Card, Row, Col, Space, notification, Divider } from 'antd';
import { UserAddOutlined, KeyOutlined, MailOutlined, IdcardOutlined, SolutionOutlined, PhoneOutlined, CalendarOutlined, BankOutlined } from '@ant-design/icons';
import axiosClient from '../../services/api';
import './StaffManagement.css';

const { Option } = Select;

const StaffManagement = () => {
  const [form] = Form.FormInstance ? Form.useForm() : [null]; // Ant Design 5 safe destructuring
  const [antdForm] = Form.useForm();
  const [loading, setLoading] = useState(false);

  const onFinish = async (values) => {
    setLoading(true);
    try {
      // Chuẩn bị dữ liệu gửi đi (format date)
      const payload = {
        username: values.username,
        password: values.password,
        email: values.email,
        fullName: values.fullName,
        roles: [values.role], // Gửi dạng mảng Set<Role>
        practitionerLicense: values.practitionerLicense || null,
        department: values.department || null,
        roomId: values.roomId || null,
        phone: values.phone || null,
        dateOfBirth: values.dateOfBirth ? values.dateOfBirth.format('YYYY-MM-DD') : null,
        startDate: values.startDate ? values.startDate.format('YYYY-MM-DD') : null,
      };

      await axiosClient.post('/admin/staff/create', payload);

      notification.success({
        message: 'Thành công',
        description: `Đã tạo tài khoản nhân viên y tế "${values.fullName}" với vai trò ${values.role} thành công!`,
        placement: 'topRight'
      });

      antdForm.resetFields();
    } catch (error) {
      console.error('Lỗi khi tạo nhân viên:', error);
      notification.error({
        message: 'Lỗi tạo tài khoản',
        description: error.response?.data?.message || 'Có lỗi xảy ra, vui lòng kiểm tra lại dữ liệu.',
        placement: 'topRight'
      });
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="staff-management-container">
      <Card className="glass-card provision-card" title={
        <div className="card-title-custom">
          <UserAddOutlined style={{ fontSize: '24px', color: 'var(--primary-color)' }} />
          <span>Cấp Tài Khoản Nhân Viên Y Tế</span>
        </div>
      }>
        <p className="subtitle">
          Chức năng dành riêng cho Quản trị viên để cấp quyền truy cập hệ thống HIS cho Bác sĩ, Điều dưỡng, và Nhân viên quầy tiếp đón.
        </p>
        <Divider />

        <Form
          form={antdForm}
          name="create_staff"
          layout="vertical"
          onFinish={onFinish}
          autoComplete="off"
          requiredMark="optional"
        >
          <h3 className="section-title">1. Thông tin tài khoản</h3>
          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="username"
                label="Tên đăng nhập"
                rules={[
                  { required: true, message: 'Vui lòng nhập tên đăng nhập!' },
                  { min: 4, message: 'Tên đăng nhập phải dài ít nhất 4 ký tự!' }
                ]}
              >
                <Input prefix={<UserAddOutlined />} placeholder="Ví dụ: dr.quocnam" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="password"
                label="Mật khẩu ban đầu"
                rules={[
                  { required: true, message: 'Vui lòng nhập mật khẩu!' },
                  { min: 6, message: 'Mật khẩu phải dài ít nhất 6 ký tự!' }
                ]}
              >
                <Input.Password prefix={<KeyOutlined />} placeholder="Nhập mật khẩu an toàn" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="email"
                label="Email liên hệ"
                rules={[
                  { required: true, message: 'Vui lòng nhập email!' },
                  { type: 'email', message: 'Định dạng email không hợp lệ!' }
                ]}
              >
                <Input prefix={<MailOutlined />} placeholder="dr.nam@novacare.vn" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="role"
                label="Vai trò (Role)"
                rules={[{ required: true, message: 'Vui lòng chọn vai trò!' }]}
                initialValue="DOCTOR"
              >
                <Select placeholder="Chọn vai trò của nhân viên">
                  <Option value="DOCTOR">DOCTOR (Bác sĩ chuyên khoa)</Option>
                  <Option value="NURSE">NURSE (Điều dưỡng / Y tá)</Option>
                  <Option value="RECEPTIONIST">RECEPTIONIST (Lễ tân / Quầy tiếp đón)</Option>
                  <Option value="PHARMACIST">PHARMACIST (Dược sĩ / Quầy thuốc)</Option>
                  <Option value="ACCOUNTANT">ACCOUNTANT (Kế toán viện phí)</Option>
                  <Option value="LAB_TECH">LAB_TECH (Kỹ thuật viên Xét nghiệm)</Option>
                  <Option value="RADIOLOGY_TECH">RADIOLOGY_TECH (Kỹ thuật viên CĐHA)</Option>
                  <Option value="RADIOLOGIST">RADIOLOGIST (Bác sĩ Chẩn đoán hình ảnh)</Option>
                  <Option value="ADMIN">ADMIN (Quản trị viên hệ thống)</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Divider style={{ margin: '16px 0' }} />
          <h3 className="section-title">2. Thông tin chuyên môn & cá nhân</h3>

          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="fullName"
                label="Họ và tên thật"
                rules={[{ required: true, message: 'Vui lòng nhập họ tên nhân viên!' }]}
              >
                <Input prefix={<IdcardOutlined />} placeholder="Ví dụ: Nguyễn Quốc Nam" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="phone"
                label="Số điện thoại di động"
                rules={[{ pattern: /^[0-9+]{9,11}$/, message: 'Số điện thoại không đúng định dạng!' }]}
              >
                <Input prefix={<PhoneOutlined />} placeholder="0901234567" />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} sm={12}>
              <Form.Item
                name="practitionerLicense"
                label="Số chứng chỉ hành nghề (CCHN)"
                tooltip="Bắt buộc đối với Bác sĩ để ký đơn thuốc và chỉ định xét nghiệm"
              >
                <Input prefix={<SolutionOutlined />} placeholder="Ví dụ: 012345/BYT-CCHN" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={12}>
              <Form.Item
                name="department"
                label="Khoa chuyên môn"
              >
                <Select placeholder="Chọn khoa công tác" allowClear>
                  <Option value="Nội tổng quát">Khoa Nội tổng quát</Option>
                  <Option value="Ngoại chấn thương">Khoa Ngoại chấn thương</Option>
                  <Option value="Nhi khoa">Khoa Nhi</Option>
                  <Option value="Sản phụ khoa">Khoa Sản phụ khoa</Option>
                  <Option value="Tai Mũi Họng">Khoa Tai Mũi Họng</Option>
                  <Option value="Răng Hàm Mặt">Khoa Răng Hàm Mặt</Option>
                  <Option value="Dược">Khoa Dược</Option>
                  <Option value="Xét nghiệm">Khoa Xét nghiệm</Option>
                  <Option value="Chẩn đoán hình ảnh">Khoa Chẩn đoán hình ảnh</Option>
                  <Option value="Tiếp đón & CSKH">Bộ phận Tiếp đón & CSKH</Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col xs={24} sm={8}>
              <Form.Item
                name="roomId"
                label="Mã phòng làm việc"
              >
                <Input prefix={<BankOutlined />} placeholder="Ví dụ: P204, P301" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={8}>
              <Form.Item
                name="dateOfBirth"
                label="Ngày sinh"
              >
                <DatePicker prefix={<CalendarOutlined />} style={{ width: '100%' }} format="DD/MM/YYYY" placeholder="Chọn ngày sinh" />
              </Form.Item>
            </Col>
            <Col xs={24} sm={8}>
              <Form.Item
                name="startDate"
                label="Ngày bắt đầu công tác"
              >
                <DatePicker prefix={<CalendarOutlined />} style={{ width: '100%' }} format="DD/MM/YYYY" placeholder="Chọn ngày vào làm" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item style={{ marginTop: '24px', textAlign: 'right' }}>
            <Space>
              <Button onClick={() => antdForm.resetFields()} disabled={loading}>
                Nhập lại
              </Button>
              <Button type="primary" htmlType="submit" loading={loading}>
                Tạo tài khoản nhân viên
              </Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default StaffManagement;
