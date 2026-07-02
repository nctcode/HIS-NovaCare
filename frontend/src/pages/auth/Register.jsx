import React, { useState } from 'react';
import { Form, Input, Button, message, Alert } from 'antd';
import { UserOutlined, LockOutlined, MailOutlined, SafetyCertificateOutlined, InfoCircleOutlined } from '@ant-design/icons';
import { motion } from 'framer-motion';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { getDashboardPath } from '../../utils/roles';
import './AuthPage.css';

const Register = () => {
  const [loading, setLoading] = useState(false);
  const { register, isAuthenticated, user } = useAuth();
  const navigate = useNavigate();

  React.useEffect(() => {
    if (isAuthenticated && user) {
      navigate(getDashboardPath(user));
    }
  }, [isAuthenticated, user, navigate]);

  const handleRegister = async (values) => {
    if (values.password !== values.confirmPassword) {
      message.error('Mật khẩu nhập lại không trùng khớp!');
      return;
    }

    setLoading(true);
    const result = await register(values.username, values.email, values.password);
    setLoading(false);
    
    if (result.success) {
      message.success('Đăng ký thành công! Vui lòng đăng nhập.');
      navigate('/login');
    } else {
      message.error(result.message);
    }
  };

  return (
    <div className="auth-page-wrapper">
      <div className="auth-visual">
        <div className="ai-bg-elements" style={{ zIndex: 1 }}>
          <div className="ai-grid-pattern"></div>
          <div className="ai-glow-1"></div>
        </div>
        <motion.div 
          className="auth-visual-content"
          initial={{ opacity: 0, x: -50 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.8 }}
        >
          <SafetyCertificateOutlined style={{ fontSize: '80px', marginBottom: '24px', opacity: 0.9, color: '#fff' }} />
          <h1>NovaCare System</h1>
          <p>
            Chào mừng bạn đến với hệ sinh thái y tế thông minh. Đăng ký để quản lý lịch khám, hồ sơ sức khỏe và trải nghiệm dịch vụ chăm sóc cao cấp.
          </p>
        </motion.div>
      </div>

      <div className="auth-form-container" style={{ flexDirection: 'column', overflowY: 'auto' }}>
        <motion.div 
          className="auth-glass-card"
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, delay: 0.2 }}
          style={{ width: '100%', maxWidth: '500px', margin: '40px 0' }}
        >
          <div className="auth-logo">
            <SafetyCertificateOutlined />
            NovaCare
          </div>

          <h2 style={{ textAlign: 'center', marginBottom: 8, color: 'var(--text-primary)' }}>Đăng ký tài khoản</h2>
          <p style={{ textAlign: 'center', color: 'var(--text-secondary)', marginBottom: 24, fontSize: '0.9rem' }}>
            Hệ thống quản lý thông tin bệnh viện
          </p>

          <Alert
            message="Thông báo quan trọng"
            description="Form đăng ký này chỉ dành cho Bệnh nhân. Nhân viên y tế (Bác sĩ, Y tá, Lễ tân...) vui lòng liên hệ Ban quản trị (Admin) để được cấp tài khoản hệ thống."
            type="info"
            showIcon
            icon={<InfoCircleOutlined />}
            style={{ marginBottom: 24, borderRadius: '8px' }}
          />

          <Form 
            name="register" 
            onFinish={handleRegister} 
            layout="vertical" 
            size="large"
          >
            <Form.Item
              name="username"
              label="Tên đăng nhập"
              rules={[
                { required: true, message: 'Vui lòng nhập tên đăng nhập!' },
                { min: 3, message: 'Tên đăng nhập ít nhất 3 ký tự!' },
                { pattern: /^[a-zA-Z0-9_]+$/, message: 'Tên đăng nhập chỉ chứa chữ cái, số và dấu gạch dưới!' }
              ]}
            >
              <Input prefix={<UserOutlined />} placeholder="Nhập username mong muốn" />
            </Form.Item>
            
            <Form.Item
              name="email"
              label="Địa chỉ Email"
              rules={[
                { required: true, message: 'Vui lòng nhập email!' },
                { type: 'email', message: 'Địa chỉ email không đúng định dạng!' }
              ]}
            >
              <Input prefix={<MailOutlined />} placeholder="Nhập địa chỉ email" />
            </Form.Item>

            <Form.Item
              name="password"
              label="Mật khẩu"
              rules={[
                { required: true, message: 'Vui lòng nhập mật khẩu!' },
                { min: 6, message: 'Mật khẩu phải chứa ít nhất 6 ký tự!' }
              ]}
            >
              <Input.Password prefix={<LockOutlined />} placeholder="Nhập mật khẩu (tối thiểu 6 ký tự)" />
            </Form.Item>

            <Form.Item
              name="confirmPassword"
              label="Xác nhận mật khẩu"
              dependencies={['password']}
              rules={[
                { required: true, message: 'Vui lòng nhập lại mật khẩu!' },
                ({ getFieldValue }) => ({
                  validator(_, value) {
                    if (!value || getFieldValue('password') === value) {
                      return Promise.resolve();
                    }
                    return Promise.reject(new Error('Mật khẩu nhập lại không trùng khớp!'));
                  },
                }),
              ]}
            >
              <Input.Password prefix={<LockOutlined />} placeholder="Nhập lại mật khẩu" />
            </Form.Item>

            <Form.Item style={{ marginBottom: 12 }}>
              <Button type="primary" htmlType="submit" block loading={loading}>
                Đăng ký ngay
              </Button>
            </Form.Item>
          </Form>

          <div style={{ textAlign: 'center', marginTop: 16 }}>
            Đã có tài khoản? <Link to="/login" style={{ fontWeight: 600 }}>Đăng nhập ngay</Link>
          </div>
        </motion.div>
      </div>
    </div>
  );
};

export default Register;
