import React, { useState } from 'react';
import { Form, Input, Button, message, Card, Tooltip } from 'antd';
import { 
  UserOutlined, LockOutlined, SafetyCertificateOutlined,
  CrownOutlined, MedicineBoxOutlined, HeartOutlined, 
  CustomerServiceOutlined, ContainerOutlined, DollarOutlined, 
  ExperimentOutlined 
} from '@ant-design/icons';
import { motion } from 'framer-motion';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { getDashboardPath } from '../../utils/roles';
import { DEMO_ACCOUNTS } from '../../constants/demoAccounts';
import './AuthPage.css';

const renderDemoIcon = (iconName, color) => {
  const props = { style: { color, fontSize: '20px' } };
  switch (iconName) {
    case 'CrownOutlined': return <CrownOutlined {...props} />;
    case 'MedicineBoxOutlined': return <MedicineBoxOutlined {...props} />;
    case 'HeartOutlined': return <HeartOutlined {...props} />;
    case 'CustomerServiceOutlined': return <CustomerServiceOutlined {...props} />;
    case 'ContainerOutlined': return <ContainerOutlined {...props} />;
    case 'DollarOutlined': return <DollarOutlined {...props} />;
    case 'ExperimentOutlined': return <ExperimentOutlined {...props} />;
    default: return <UserOutlined {...props} />;
  }
};

const Login = () => {
  const [loading, setLoading] = useState(false);
  const { login, isAuthenticated, user } = useAuth();
  const [form] = Form.useForm();
  const navigate = useNavigate();

  React.useEffect(() => {
    if (isAuthenticated && user) {
      navigate(getDashboardPath(user));
    }
  }, [isAuthenticated, user, navigate]);

  const handleLogin = async (values) => {
    setLoading(true);
    // values.loginId matches both username and email input
    const result = await login(values.loginId, values.password);
    setLoading(false);
    
    if (result.success) {
      message.success('Đăng nhập thành công!');
      navigate(getDashboardPath(result.user));
    } else {
      message.error(result.message);
    }
  };

  const handleSelectDemo = (demo) => {
    // Fill the form dynamically using the email (to show off email/loginId login feature)
    form.setFieldsValue({
      loginId: demo.email,
      password: demo.password
    });
    message.info(`Đã chọn tài khoản demo: ${demo.staffName} (${demo.role})`);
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
            Đăng nhập để quản lý lịch khám, hồ sơ sức khỏe và trải nghiệm dịch vụ chăm sóc cao cấp.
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

          <h2 style={{ textAlign: 'center', marginBottom: 8, color: 'var(--text-primary)' }}>Đăng nhập</h2>
          <p style={{ textAlign: 'center', color: 'var(--text-secondary)', marginBottom: 24, fontSize: '0.9rem' }}>
            Hệ thống Thông tin Bệnh viện Doanh nghiệp
          </p>

          <Form 
            form={form}
            name="login" 
            onFinish={handleLogin} 
            layout="vertical" 
            size="large"
          >
            <Form.Item
              name="loginId"
              label="Tên đăng nhập hoặc Email"
              rules={[{ required: true, message: 'Vui lòng nhập tên đăng nhập hoặc email!' }]}
            >
              <Input prefix={<UserOutlined />} placeholder="Nhập username hoặc email" />
            </Form.Item>
            <Form.Item
              name="password"
              label="Mật khẩu"
              rules={[{ required: true, message: 'Vui lòng nhập mật khẩu!' }]}
            >
              <Input.Password prefix={<LockOutlined />} placeholder="Nhập mật khẩu" />
            </Form.Item>
            <Form.Item style={{ marginBottom: 12 }}>
              <Button type="primary" htmlType="submit" block loading={loading}>
                Đăng nhập
              </Button>
            </Form.Item>
          </Form>

          <div style={{ textAlign: 'center', color: 'var(--text-secondary)' }}>
            Chưa có tài khoản? <Link to="/register" style={{ fontWeight: 600 }}>Đăng ký ngay</Link>
          </div>

          <div style={{ marginTop: 32 }}>
            <h4 style={{ color: 'var(--text-secondary)', marginBottom: 16, textAlign: 'center', fontSize: '0.85rem', textTransform: 'uppercase', letterSpacing: '0.5px' }}>
              Tài khoản Demo nhanh (Click để điền)
            </h4>
            <div style={{ 
              display: 'grid', 
              gridTemplateColumns: 'repeat(auto-fill, minmax(105px, 1fr))', 
              gap: '10px' 
            }}>
              {DEMO_ACCOUNTS.map((demo) => (
                <Tooltip 
                  key={demo.username} 
                  title={
                    <div>
                      <strong>{demo.staffName}</strong>
                      {demo.department && <div>{demo.department}</div>}
                      <div style={{ fontSize: '0.8rem', marginTop: 4 }}>ID: {demo.email}</div>
                      <div style={{ fontSize: '0.8rem' }}>PW: {demo.password}</div>
                    </div>
                  }
                  placement="top"
                >
                  <motion.div
                    whileHover={{ scale: 1.05, translateY: -2 }}
                    whileTap={{ scale: 0.95 }}
                    onClick={() => handleSelectDemo(demo)}
                    style={{
                      border: `1px solid ${demo.color}40`,
                      borderRadius: '8px',
                      padding: '12px 8px',
                      textAlign: 'center',
                      background: `${demo.color}08`,
                      cursor: 'pointer',
                      boxShadow: '0 2px 8px rgba(0,0,0,0.02)',
                      transition: 'all 0.3s ease'
                    }}
                  >
                    <div style={{ marginBottom: 6 }}>
                      {renderDemoIcon(demo.icon, demo.color)}
                    </div>
                    <div style={{ fontSize: '0.75rem', fontWeight: 700, color: '#434343', textTransform: 'uppercase' }}>
                      {demo.role.replace('_', ' ')}
                    </div>
                  </motion.div>
                </Tooltip>
              ))}
            </div>
          </div>
        </motion.div>
      </div>
    </div>
  );
};

export default Login;
