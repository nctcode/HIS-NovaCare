import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Space, Button, List, Badge, Modal, Form, Input, InputNumber, Select, Radio, Tabs, Typography, Popconfirm, message, Divider } from 'antd';
import { 
  BellOutlined, 
  MailOutlined, 
  MessageOutlined, 
  CheckOutlined, 
  DeleteOutlined, 
  CalendarOutlined, 
  FileTextOutlined, 
  DollarOutlined, 
  NotificationOutlined,
  SettingOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { notificationApi } from '../../api/notificationApi';
import { useAuth } from '../../context/AuthContext';
import { ROLES } from '../../utils/roles';

const { Title, Text, Paragraph } = Typography;
const { Option } = Select;

const NotificationsPage = () => {
  const { user } = useAuth();
  const isAdmin = user?.roles?.includes(ROLES.ADMIN);

  const [loading, setLoading] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  
  // Pagination/Filter states
  const [currentTab, setCurrentTab] = useState('ALL'); // ALL, PENDING, SENT, FAILED, READ
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalItems, setTotalItems] = useState(0);

  // Detail Modal
  const [selectedNotification, setSelectedNotification] = useState(null);
  const [detailVisible, setDetailVisible] = useState(false);

  // Admin Send Modal
  const [adminModalVisible, setAdminModalVisible] = useState(false);
  const [adminForm] = Form.useForm();
  const [sendingManual, setSendingManual] = useState(false);

  // Admin Templates State
  const [templates, setTemplates] = useState([]);
  const [loadingTemplates, setLoadingTemplates] = useState(false);

  useEffect(() => {
    fetchNotifications();
    fetchUnreadCount();
    if (isAdmin) {
      fetchTemplates();
    }
  }, [currentTab, currentPage, pageSize]);

  const fetchNotifications = async () => {
    setLoading(true);
    try {
      const params = {
        page: currentPage,
        size: pageSize,
      };
      
      if (currentTab === 'UNREAD') {
        params.status = 'SENT'; // Unread IN_APP status is SENT, but readAt is null
      } else if (currentTab !== 'ALL') {
        params.status = currentTab;
      }

      const res = await notificationApi.getNotifications(params);
      
      // If we filtered 'UNREAD' at frontend (since backend filters by recipient & status in general)
      let dataList = res.content || [];
      if (currentTab === 'UNREAD') {
        dataList = dataList.filter(n => n.channel === 'IN_APP' && !n.readAt);
      }
      
      setNotifications(dataList);
      setTotalItems(res.totalElements || dataList.length);
    } catch (error) {
      message.error('Không thể tải danh sách thông báo');
    } finally {
      setLoading(false);
    }
  };

  const fetchUnreadCount = async () => {
    try {
      const count = await notificationApi.getUnreadCount();
      setUnreadCount(count);
    } catch (err) {
      console.warn('Failed to load unread count');
    }
  };

  const fetchTemplates = async () => {
    setLoadingTemplates(true);
    try {
      const list = await notificationApi.getAdminTemplates();
      setTemplates(list);
    } catch (err) {
      console.warn('Failed to fetch templates list');
    } finally {
      setLoadingTemplates(false);
    }
  };

  const handleMarkAsRead = async (id) => {
    try {
      await notificationApi.markAsRead(id);
      message.success('Đã đánh dấu đã đọc');
      fetchNotifications();
      fetchUnreadCount();
    } catch (error) {
      message.error('Thao tác thất bại');
    }
  };

  const handleMarkAllAsRead = async () => {
    try {
      await notificationApi.markAllAsRead();
      message.success('Đã đọc tất cả thông báo');
      fetchNotifications();
      fetchUnreadCount();
    } catch (error) {
      message.error('Thao tác thất bại');
    }
  };

  const handleDeleteNotification = async (id) => {
    try {
      await notificationApi.deleteNotification(id);
      message.success('Đã xóa thông báo');
      fetchNotifications();
      fetchUnreadCount();
    } catch (error) {
      message.error('Xóa thất bại');
    }
  };

  const handleViewDetails = (item) => {
    setSelectedNotification(item);
    setDetailVisible(true);
    if (item.channel === 'IN_APP' && !item.readAt) {
      handleMarkAsRead(item.id);
    }
  };

  const handleAdminSend = async (values) => {
    setSendingManual(true);
    try {
      const payload = {
        recipientId: values.recipientId,
        recipientType: values.recipientType,
        channel: values.channel,
        type: values.type,
        subject: values.subject,
        content: values.content,
        referenceId: values.referenceId || null,
        referenceType: values.referenceType || null
      };

      await notificationApi.sendManualNotification(payload);
      message.success('Đã gửi thông báo thủ công thành công');
      setAdminModalVisible(false);
      adminForm.resetFields();
      fetchNotifications();
    } catch (error) {
      message.error(error.response?.data?.message || 'Không thể gửi thông báo');
    } finally {
      setSendingManual(false);
    }
  };

  const getNotificationIcon = (type) => {
    const size = 22;
    if (type?.includes('APPOINTMENT')) {
      return <CalendarOutlined style={{ fontSize: size, color: '#1890ff' }} />;
    }
    if (type?.includes('INVOICE')) {
      return <FileTextOutlined style={{ fontSize: size, color: '#faad14' }} />;
    }
    if (type?.includes('PAYMENT')) {
      return <DollarOutlined style={{ fontSize: size, color: '#52c41a' }} />;
    }
    return <NotificationOutlined style={{ fontSize: size, color: '#722ed1' }} />;
  };

  const getChannelTag = (channel) => {
    const map = {
      EMAIL: { color: 'blue', text: 'Email' },
      SMS: { color: 'purple', text: 'SMS' },
      IN_APP: { color: 'green', text: 'Ứng dụng' },
      PUSH: { color: 'orange', text: 'Push' }
    };
    const c = map[channel] || { color: 'default', text: channel };
    return <Tag color={c.color}>{c.text}</Tag>;
  };

  const getStatusTag = (status, readAt) => {
    if (status === 'READ' || readAt) {
      return <Tag color="green">Đã đọc</Tag>;
    }
    const map = {
      PENDING: { color: 'gold', text: 'Chờ gửi' },
      SENT: { color: 'blue', text: 'Đã gửi (Chưa đọc)' },
      FAILED: { color: 'red', text: 'Thất bại' }
    };
    const s = map[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const templateColumns = [
    {
      title: 'Mã Template',
      dataIndex: 'templateCode',
      key: 'templateCode',
      width: '25%',
      render: (text) => <Text code>{text}</Text>
    },
    {
      title: 'Tên mẫu',
      dataIndex: 'name',
      key: 'name',
      width: '25%'
    },
    {
      title: 'Kênh gửi',
      dataIndex: 'channel',
      key: 'channel',
      width: '15%',
      render: (channel) => getChannelTag(channel)
    },
    {
      title: 'Tiêu đề Email / Mẫu gửi',
      dataIndex: 'subjectTemplate',
      key: 'subjectTemplate',
      width: '25%',
      render: (subj, record) => subj || record.bodyTemplate.substring(0, 40) + '...'
    },
    {
      title: 'Trạng thái',
      dataIndex: 'active',
      key: 'active',
      width: '10%',
      render: (active) => active ? <Tag color="success">Kích hoạt</Tag> : <Tag color="default">Tắt</Tag>
    }
  ];

  return (
    <div className="notifications-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <div>
          <h2 style={{ margin: 0 }}>Hộp thư Thông báo</h2>
          <span style={{ color: '#666' }}>Theo dõi các thông tin nhắc nhở, lịch khám, hóa đơn và cấp phát dược phẩm của bạn.</span>
        </div>
        <Space>
          {unreadCount > 0 && (
            <Button icon={<CheckOutlined />} onClick={handleMarkAllAsRead}>
              Đọc tất cả ({unreadCount})
            </Button>
          )}
          {isAdmin && (
            <Button type="primary" icon={<NotificationOutlined />} onClick={() => setAdminModalVisible(true)}>
              Gửi thông báo thủ công
            </Button>
          )}
        </Space>
      </div>

      <Tabs 
        defaultActiveKey="ALL" 
        onChange={(key) => {
          setCurrentTab(key);
          setCurrentPage(0);
        }}
        className="glass-panel"
        style={{ padding: 16 }}
      >
        <Tabs.TabPane tab={<span>Tất cả</span>} key="ALL">
          <List
            loading={loading}
            dataSource={notifications}
            pagination={{
              current: currentPage + 1,
              pageSize: pageSize,
              total: totalItems,
              onChange: (page) => setCurrentPage(page - 1)
            }}
            renderItem={(item) => (
              <List.Item
                actions={[
                  item.channel === 'IN_APP' && !item.readAt && (
                    <Button size="small" type="link" onClick={() => handleMarkAsRead(item.id)}>Đọc</Button>
                  ),
                  <Popconfirm
                    title="Xóa thông báo này?"
                    onConfirm={() => handleDeleteNotification(item.id)}
                    okText="Xóa"
                    cancelText="Hủy"
                  >
                    <Button size="small" type="text" danger icon={<DeleteOutlined />} />
                  </Popconfirm>
                ]}
                style={{
                  padding: '16px 24px',
                  borderBottom: '1px solid #f0f0f0',
                  background: item.channel === 'IN_APP' && !item.readAt ? '#f0f5ff' : 'transparent',
                  transition: 'background 0.3s'
                }}
              >
                <List.Item.Meta
                  avatar={getNotificationIcon(item.type)}
                  title={
                    <Space>
                      <a onClick={() => handleViewDetails(item)} style={{ fontWeight: item.channel === 'IN_APP' && !item.readAt ? 'bold' : 'normal' }}>
                        {item.subject || 'Thông báo hệ thống'}
                      </a>
                      {getChannelTag(item.channel)}
                      {getStatusTag(item.status, item.readAt)}
                    </Space>
                  }
                  description={
                    <div>
                      <Paragraph ellipsis={{ rows: 2 }} style={{ margin: 0, color: '#333' }}>
                        {item.content.replace(/<[^>]*>?/gm, '')}
                      </Paragraph>
                      <small style={{ color: '#999' }}>{dayjs(item.createdAt).format('DD/MM/YYYY HH:mm')}</small>
                    </div>
                  }
                />
              </List.Item>
            )}
          />
        </Tabs.TabPane>

        <Tabs.TabPane tab={<span>Chưa đọc <Badge count={unreadCount} style={{ backgroundColor: '#ff4d4f' }} /></span>} key="UNREAD">
          <List
            loading={loading}
            dataSource={notifications}
            pagination={{
              current: currentPage + 1,
              pageSize: pageSize,
              total: totalItems,
              onChange: (page) => setCurrentPage(page - 1)
            }}
            renderItem={(item) => (
              <List.Item
                actions={[
                  <Button size="small" type="link" onClick={() => handleMarkAsRead(item.id)}>Đọc</Button>,
                  <Popconfirm title="Xóa thông báo này?" onConfirm={() => handleDeleteNotification(item.id)}>
                    <Button size="small" type="text" danger icon={<DeleteOutlined />} />
                  </Popconfirm>
                ]}
                style={{
                  padding: '16px 24px',
                  borderBottom: '1px solid #f0f0f0',
                  background: '#f0f5ff'
                }}
              >
                <List.Item.Meta
                  avatar={getNotificationIcon(item.type)}
                  title={
                    <Space>
                      <a onClick={() => handleViewDetails(item)} style={{ fontWeight: 'bold' }}>
                        {item.subject || 'Thông báo hệ thống'}
                      </a>
                      {getChannelTag(item.channel)}
                    </Space>
                  }
                  description={
                    <div>
                      <Paragraph ellipsis={{ rows: 2 }} style={{ margin: 0 }}>
                        {item.content.replace(/<[^>]*>?/gm, '')}
                      </Paragraph>
                      <small style={{ color: '#999' }}>{dayjs(item.createdAt).format('DD/MM/YYYY HH:mm')}</small>
                    </div>
                  }
                />
              </List.Item>
            )}
          />
        </Tabs.TabPane>

        {isAdmin && (
          <Tabs.TabPane tab={<span><SettingOutlined /> Quản lý Mẫu gửi (Admin)</span>} key="TEMPLATES">
            <Table
              dataSource={templates}
              columns={templateColumns}
              rowKey="id"
              loading={loadingTemplates}
              pagination={false}
              bordered
            />
          </Tabs.TabPane>
        )}
      </Tabs>

      {/* Detail Modal */}
      <Modal
        title={selectedNotification?.subject || 'Chi tiết thông báo'}
        visible={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={[
          <Button key="close" type="primary" onClick={() => setDetailVisible(false)}>
            Đóng lại
          </Button>
        ]}
        destroyOnClose
      >
        {selectedNotification && (
          <div>
            <div style={{ marginBottom: 16 }}>
              <Space>
                {getChannelTag(selectedNotification.channel)}
                {getStatusTag(selectedNotification.status, selectedNotification.readAt)}
                <span style={{ color: '#999' }}>
                  {dayjs(selectedNotification.createdAt).format('DD/MM/YYYY HH:mm')}
                </span>
              </Space>
            </div>
            
            <Divider style={{ margin: '12px 0' }} />
            
            <div 
              style={{ padding: 16, backgroundColor: '#fafafa', borderRadius: 8, minHeight: 120 }}
              dangerouslySetInnerHTML={{ __html: selectedNotification.content }} 
            />
            
            {selectedNotification.referenceId && (
              <div style={{ marginTop: 16 }}>
                <Text type="secondary">
                  Tham chiếu: {selectedNotification.referenceType} (Mã ID: {selectedNotification.referenceId})
                </Text>
              </div>
            )}
          </div>
        )}
      </Modal>

      {/* Admin Manual Send Modal */}
      <Modal
        title={
          <Space>
            <NotificationOutlined style={{ color: '#1890ff' }} />
            <span>Gửi thông báo thủ công đến người dùng</span>
          </Space>
        }
        visible={adminModalVisible}
        onCancel={() => setAdminModalVisible(false)}
        footer={null}
        destroyOnClose
      >
        <Form
          form={adminForm}
          layout="vertical"
          onFinish={handleAdminSend}
          initialValues={{
            recipientType: 'PATIENT',
            channel: 'IN_APP',
            type: 'SYSTEM_ALERT'
          }}
        >
          <Form.Item
            label="Phân loại người nhận"
            name="recipientType"
            rules={[{ required: true }]}
          >
            <Radio.Group>
              <Radio value="PATIENT">Bệnh nhân (PATIENT)</Radio>
              <Radio value="DOCTOR">Bác sĩ (DOCTOR)</Radio>
              <Radio value="STAFF">Nhân viên y tế (STAFF)</Radio>
            </Radio.Group>
          </Form.Item>

          <Form.Item
            label="ID Profile Người nhận"
            name="recipientId"
            rules={[{ required: true, message: 'Nhập ID profile' }]}
          >
            <InputNumber style={{ width: '100%' }} placeholder="Ví dụ: 1, 2..." min={1} />
          </Form.Item>

          <Form.Item
            label="Kênh truyền thông báo"
            name="channel"
            rules={[{ required: true }]}
          >
            <Radio.Group optionType="button">
              <Radio.Button value="IN_APP">In-App</Radio.Button>
              <Radio.Button value="EMAIL">Email</Radio.Button>
              <Radio.Button value="SMS">SMS</Radio.Button>
            </Radio.Group>
          </Form.Item>

          <Form.Item
            label="Loại thông báo"
            name="type"
            rules={[{ required: true }]}
          >
            <Select>
              <Option value="APPOINTMENT_CONFIRMATION">Xác nhận lịch hẹn</Option>
              <Option value="APPOINTMENT_REMINDER">Nhắc nhở lịch khám</Option>
              <Option value="PRESCRIPTION_DISPENSED">Cấp phát thuốc</Option>
              <Option value="INVOICE_CREATED">Hóa đơn phát sinh</Option>
              <Option value="PAYMENT_RECEIVED">Xác nhận thanh toán</Option>
              <Option value="SYSTEM_ALERT">Cảnh báo hệ thống</Option>
            </Select>
          </Form.Item>

          <Form.Item
            label="Tiêu đề thông báo (Chỉ áp dụng Email)"
            name="subject"
          >
            <Input placeholder="Nhập tiêu đề..." />
          </Form.Item>

          <Form.Item
            label="Nội dung thông báo (Hỗ trợ định dạng HTML cho Email)"
            name="content"
            rules={[{ required: true, message: 'Vui lòng nhập nội dung thông báo' }]}
          >
            <Input.TextArea placeholder="Nhập nội dung thông báo..." rows={4} />
          </Form.Item>

          <Space style={{ width: '100%', justifyContent: 'flex-end', marginTop: 16 }}>
            <Button onClick={() => setAdminModalVisible(false)}>Hủy bỏ</Button>
            <Button type="primary" htmlType="submit" loading={sendingManual}>
              Gửi ngay
            </Button>
          </Space>
        </Form>
      </Modal>
    </div>
  );
};

export default NotificationsPage;
