import React, { useState } from 'react';
import { Tabs, Form, Input, Button, message } from 'antd';
import { UserOutlined, LockOutlined, MailOutlined, SafetyCertificateOutlined } from '@ant-design/icons';
import { motion } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import './AuthPage.css';

const AuthPage = () => {
  const [activeTab, setActiveTab] = useState('login');
  const [loading, setLoading] = useState(false);
  const { login, register, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  React.useEffect(() => {
    if (isAuthenticated) {
      navigate('/admin');
    }
  }, [isAuthenticated, navigate]);

  const handleLogin = async (values) => {
    setLoading(true);
    const result = await login(values.username, values.password);
    setLoading(false);
    
    if (result.success) {
      message.success('Đăng nhập thành công!');
      navigate('/admin');
    } else {
      message.error(result.message);
    }
  };

  const handleRegister = async (values) => {
    setLoading(true);
    const result = await register(values.username, values.email, values.password);
    setLoading(false);
    
    if (result.success) {
      message.success('Đăng ký thành công! Vui lòng đăng nhập.');
      setActiveTab('login');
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
          <SafetyCertificateOutlined style={{ fontSize: '80px', marginBottom: '24px', opacity: 0.9 }} />
          <h1>NovaCare System</h1>
          <p>
            Chào mừng bạn đến với hệ sinh thái y tế thông minh. Đăng nhập để quản lý lịch khám, hồ sơ sức khỏe và trải nghiệm dịch vụ chăm sóc cao cấp.
          </p>
        </motion.div>
      </div>

      <div className="auth-form-container">
        <motion.div 
          className="auth-glass-card"
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, delay: 0.2 }}
        >
          <div className="auth-logo">
            <SafetyCertificateOutlined />
            NovaCare
          </div>

          <Tabs 
            activeKey={activeTab} 
            onChange={setActiveTab}
            centered
            items={[
              {
                key: 'login',
                label: 'Đăng nhập',
                children: (
                  <Form 
                    name="login" 
                    onFinish={handleLogin} 
                    layout="vertical" 
                    size="large"
                    initialValues={{ username: 'admin', password: 'Password123' }}
                  >
                    <Form.Item
                      name="username"
                      rules={[{ required: true, message: 'Vui lòng nhập tên đăng nhập!' }]}
                    >
                      <Input prefix={<UserOutlined />} placeholder="Tên đăng nhập" />
                    </Form.Item>
                    <Form.Item
                      name="password"
                      rules={[{ required: true, message: 'Vui lòng nhập mật khẩu!' }]}
                    >
                      <Input.Password prefix={<LockOutlined />} placeholder="Mật khẩu" />
                    </Form.Item>
                    <Form.Item>
                      <Button type="primary" htmlType="submit" block loading={loading}>
                        Đăng nhập
                      </Button>
                    </Form.Item>
                  </Form>
                )
              },
              {
                key: 'register',
                label: 'Đăng ký',
                children: (
                  <Form 
                    name="register" 
                    onFinish={handleRegister} 
                    layout="vertical" 
                    size="large"
                    initialValues={{ username: 'admin', email: 'admin@gmail.com', password: 'Password123' }}
                  >
                    <Form.Item
                      name="username"
                      rules={[
                        { required: true, message: 'Vui lòng nhập tên đăng nhập!' },
                        { min: 3, message: 'Tên đăng nhập ít nhất 3 ký tự!' }
                      ]}
                    >
                      <Input prefix={<UserOutlined />} placeholder="Tên đăng nhập" />
                    </Form.Item>
                    <Form.Item
                      name="email"
                      rules={[
                        { required: true, message: 'Vui lòng nhập email!' },
                        { type: 'email', message: 'Email không hợp lệ!' }
                      ]}
                    >
                      <Input prefix={<MailOutlined />} placeholder="Email" />
                    </Form.Item>
                    <Form.Item
                      name="password"
                      rules={[
                        { required: true, message: 'Vui lòng nhập mật khẩu!' },
                        { min: 8, message: 'Mật khẩu phải từ 8 ký tự trở lên!' }
                      ]}
                    >
                      <Input.Password prefix={<LockOutlined />} placeholder="Mật khẩu" />
                    </Form.Item>
                    <Form.Item>
                      <Button type="primary" htmlType="submit" block loading={loading}>
                        Đăng ký tài khoản
                      </Button>
                    </Form.Item>
                  </Form>
                )
              }
            ]}
          />
        </motion.div>
      </div>
    </div>
  );
};

export default AuthPage;
