import React from 'react';
import { Modal, Avatar, Descriptions, Tag, Button } from 'antd';
import { UserOutlined, MailOutlined, SafetyCertificateOutlined, CalendarOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import './ProfileModal.css';

const ProfileModal = ({ visible, onClose, user }) => {
  if (!user) return null;

  const getRoleColor = (role) => {
    switch(role) {
      case 'ADMIN': return 'red';
      case 'DOCTOR': return 'blue';
      case 'PATIENT': return 'green';
      default: return 'default';
    }
  };

  return (
    <Modal
      title={null}
      open={visible}
      onCancel={onClose}
      footer={[
        <Button key="close" onClick={onClose} type="primary">
          Đóng
        </Button>
      ]}
      className="profile-modal"
      width={500}
    >
      <div className="profile-header glass-panel">
        <Avatar size={100} icon={<UserOutlined />} className="profile-avatar" />
        <h2 className="profile-name">{user.username}</h2>
        <div className="profile-roles">
          {user.roles?.map(role => (
            <Tag color={getRoleColor(role)} key={role}>{role}</Tag>
          ))}
        </div>
      </div>

      <div className="profile-body">
        <Descriptions column={1} bordered size="middle">
          <Descriptions.Item label={<><UserOutlined /> Tên tài khoản</>}>
            <strong>{user.username}</strong>
          </Descriptions.Item>
          <Descriptions.Item label={<><MailOutlined /> Email</>}>
            {user.email || 'Chưa cập nhật'}
          </Descriptions.Item>
          <Descriptions.Item label={<><SafetyCertificateOutlined /> Trạng thái</>}>
            <Tag color={user.enabled ? 'success' : 'error'}>
              {user.enabled ? 'Hoạt động' : 'Bị khóa'}
            </Tag>
          </Descriptions.Item>
          <Descriptions.Item label={<><CalendarOutlined /> Ngày tham gia</>}>
            {user.createdAt ? dayjs(user.createdAt).format('DD/MM/YYYY HH:mm') : 'N/A'}
          </Descriptions.Item>
        </Descriptions>
      </div>
    </Modal>
  );
};

export default ProfileModal;
