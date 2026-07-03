import React, { useState, useEffect } from 'react';
import { Card, Table, Tag, Row, Col, Space, Button, Input, Form, Checkbox, message, Typography, Divider, Empty, Descriptions } from 'antd';
import { 
  FileSearchOutlined, 
  CheckOutlined, 
  SaveOutlined, 
  SendOutlined,
  EyeOutlined,
  DownloadOutlined
} from '@ant-design/icons';
import dayjs from 'dayjs';
import { risApi } from '../../api/risApi';

const { Title, Text, Paragraph } = Typography;

const RadiologistDashboard = () => {
  const [loading, setLoading] = useState(false);
  const [orders, setOrders] = useState([]);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [saving, setSaving] = useState(false);

  const [form] = Form.useForm();

  useEffect(() => {
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    setLoading(true);
    try {
      const list = await risApi.filterOrders({ status: 'COMPLETED' });
      setOrders(list);
    } catch (error) {
      message.error('Không thể tải danh sách chờ đọc phim');
    } finally {
      setLoading(false);
    }
  };

  const handleSelectOrder = async (order) => {
    setLoading(true);
    try {
      const details = await risApi.getOrderById(order.id);
      setSelectedOrder(details);
      
      if (details.report) {
        form.setFieldsValue({
          findings: details.report.findings,
          impression: details.report.impression,
          recommendations: details.report.recommendations,
          isUrgent: details.report.isUrgent || false,
          reportContent: details.report.reportContent
        });
      } else {
        form.resetFields();
      }
    } catch (error) {
      message.error('Không thể lấy chi tiết chỉ định');
    } finally {
      setLoading(false);
    }
  };

  const handleSaveDraft = async () => {
    if (!selectedOrder) return;
    try {
      const values = await form.validateFields();
      setSaving(true);

      const response = await risApi.createReport(selectedOrder.id, {
        findings: values.findings,
        impression: values.impression,
        recommendations: values.recommendations,
        isUrgent: values.isUrgent,
        reportContent: values.reportContent
      });

      message.success('Đã lưu nháp báo cáo kết quả thành công');
      
      // Reload details
      const details = await risApi.getOrderById(selectedOrder.id);
      setSelectedOrder(details);
    } catch (error) {
      message.error('Lỗi khi lưu nháp báo cáo');
    } finally {
      setSaving(false);
    }
  };

  const handleApproveReport = async () => {
    if (!selectedOrder) return;
    try {
      const values = await form.validateFields();
      setSaving(true);

      // 1. Save or update draft report
      const draftReport = await risApi.createReport(selectedOrder.id, {
        findings: values.findings,
        impression: values.impression,
        recommendations: values.recommendations,
        isUrgent: values.isUrgent,
        reportContent: values.reportContent
      });

      // 2. Submit report to PENDING status
      const submittedReport = await risApi.submitReport(draftReport.id);

      // 3. Validate report to COMPLETED status
      await risApi.validateReport(submittedReport.id);

      message.success('Đã duyệt và ký số trả kết quả chẩn đoán hình ảnh thành công!');
      setSelectedOrder(null);
      form.resetFields();
      fetchOrders();
    } catch (error) {
      message.error(error.response?.data?.message || 'Có lỗi xảy ra trong quá trình duyệt báo cáo');
    } finally {
      setSaving(false);
    }
  };

  const getPriorityTag = (priority) => {
    const map = {
      ROUTINE: { color: 'blue', text: 'Thường quy' },
      URGENT: { color: 'orange', text: 'Khẩn' },
      STAT: { color: 'red', text: 'Cấp cứu' }
    };
    const p = map[priority] || { color: 'default', text: priority };
    return <Tag color={p.color}>{p.text}</Tag>;
  };

  const columns = [
    {
      title: 'Mã chỉ định',
      dataIndex: 'orderCode',
      key: 'orderCode',
      render: (code) => <Text strong>{code}</Text>
    },
    {
      title: 'Bệnh nhân',
      dataIndex: 'patientName',
      key: 'patientName',
      render: (name) => <span style={{ fontWeight: 'bold' }}>{name}</span>
    },
    {
      title: 'Dịch vụ chụp',
      dataIndex: 'modalityName',
      key: 'modalityName'
    },
    {
      title: 'Mức độ',
      dataIndex: 'priority',
      key: 'priority',
      render: (p) => getPriorityTag(p)
    },
    {
      title: 'Thời gian chụp',
      dataIndex: 'performedAt',
      key: 'performedAt',
      render: (date) => dayjs(date).format('DD/MM/YYYY HH:mm')
    }
  ];

  return (
    <div className="radiologist-dashboard" style={{ padding: '24px' }}>
      <div className="page-header" style={{ marginBottom: 24 }}>
        <Title level={2} style={{ margin: 0 }}>Phân hệ Đọc kết quả Chẩn đoán Hình ảnh</Title>
        <span style={{ color: '#666' }}>Dành cho Bác sĩ Chẩn đoán hình ảnh thực hiện xem phim, viết mô tả bệnh lý và ký duyệt kết quả.</span>
      </div>

      <Row gutter={24}>
        {/* Left Side: Waiting list */}
        <Col xs={24} lg={10}>
          <Card title="Danh sách ca chụp chờ đọc kết quả" className="glass-panel" style={{ height: 'calc(100vh - 180px)', overflowY: 'auto' }}>
            <Table 
              columns={columns} 
              dataSource={orders} 
              rowKey="id"
              loading={loading && !selectedOrder}
              pagination={{ pageSize: 8 }}
              onRow={(record) => ({
                onClick: () => handleSelectOrder(record),
                style: { cursor: 'pointer', backgroundColor: selectedOrder?.id === record.id ? '#e6f7ff' : '' }
              })}
            />
          </Card>
        </Col>

        {/* Right Side: DICOM Viewer and Form */}
        <Col xs={24} lg={14}>
          {selectedOrder ? (
            <Card 
              title={`Ca chụp của bệnh nhân: ${selectedOrder.patientName}`} 
              className="glass-panel"
              style={{ height: 'calc(100vh - 180px)', overflowY: 'auto' }}
              extra={<Text code>{selectedOrder.orderCode}</Text>}
            >
              {/* Study Info Card */}
              {selectedOrder.study && (
                <div style={{ marginBottom: 24, padding: 12, backgroundColor: '#f0f2f5', borderRadius: 6 }}>
                  <Title level={5} style={{ marginTop: 0 }}>Thông tin phim DICOM (PACS)</Title>
                  <Descriptions size="small" column={2}>
                    <Descriptions.Item label="Study UID"><Text copyable style={{ fontSize: '0.8rem' }}>{selectedOrder.study.studyUid}</Text></Descriptions.Item>
                    <Descriptions.Item label="Trạm chụp">{selectedOrder.study.pacsUid}</Descriptions.Item>
                    <Descriptions.Item label="Tổng số ảnh">{selectedOrder.study.imageCount} ảnh ({selectedOrder.study.seriesCount} chuỗi)</Descriptions.Item>
                    <Descriptions.Item label="Dung lượng tệp">{(selectedOrder.study.storageSize / (1024 * 1024)).toFixed(1)} MB</Descriptions.Item>
                    <Descriptions.Item label="Mô tả ca chụp" span={2}>{selectedOrder.study.studyDescription}</Descriptions.Item>
                  </Descriptions>
                </div>
              )}

              {/* DICOM Viewer Placeholder */}
              <div style={{
                height: '280px',
                backgroundColor: '#000',
                borderRadius: '8px',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                color: '#fff',
                marginBottom: 24,
                position: 'relative',
                overflow: 'hidden'
              }}>
                <div style={{
                  position: 'absolute',
                  top: 10,
                  left: 10,
                  fontSize: '0.8rem',
                  fontFamily: 'monospace',
                  color: 'rgba(255,255,255,0.7)',
                  lineHeight: '1.4'
                }}>
                  Patient Name: {selectedOrder.patientName}<br />
                  ID: {selectedOrder.patientId}<br />
                  Modality: {selectedOrder.modalityCode}<br />
                  Date: {dayjs(selectedOrder.performedAt).format('YYYY-MM-DD HH:mm')}
                </div>
                <FileSearchOutlined style={{ fontSize: '48px', color: '#1890ff', marginBottom: 12 }} />
                <span style={{ fontSize: '1rem', fontWeight: 'bold' }}>Trình xem phim PACS DICOM (Mô phỏng)</span>
                <span style={{ fontSize: '0.8rem', color: '#888', marginTop: 4 }}>Hình ảnh X-Quang/CT/MRI chất lượng cao lưu trữ tại {selectedOrder.study?.pacsUid}</span>
                
                <Button 
                  size="small" 
                  type="dashed" 
                  ghost 
                  icon={<DownloadOutlined />} 
                  style={{ marginTop: 16 }}
                  onClick={() => message.info('Đang tải tệp DICOM nguyên bản từ PACS Server...')}
                >
                  Tải ảnh DICOM (.dcm)
                </Button>
              </div>

              {/* Form Input report */}
              <Form
                form={form}
                layout="vertical"
              >
                <Form.Item
                  label="Mô tả hình ảnh (Findings)"
                  name="findings"
                  rules={[{ required: true, message: 'Vui lòng nhập mô tả hình ảnh quan sát được' }]}
                >
                  <Input.TextArea placeholder="Mô tả chi tiết tổn thương, vị trí, kích thước..." rows={4} />
                </Form.Item>

                <Form.Item
                  label="Kết luận chẩn đoán (Impression)"
                  name="impression"
                  rules={[{ required: true, message: 'Vui lòng nhập kết luận chẩn đoán cuối cùng' }]}
                >
                  <Input.TextArea placeholder="Nhập kết luận (Ví dụ: Gãy xương đùi trái, Viêm phổi thùy...)" rows={2} style={{ fontWeight: 'bold' }} />
                </Form.Item>

                <Form.Item
                  label="Kiến nghị / Đề xuất điều trị (Recommendations)"
                  name="recommendations"
                >
                  <Input.TextArea placeholder="Lời khuyên bác sĩ (Ví dụ: Khám lại sau 2 tuần, chụp MRI kiểm tra...)" rows={2} />
                </Form.Item>

                <Form.Item
                  label="Chi tiết kỹ thuật / Ghi chú thêm"
                  name="reportContent"
                >
                  <Input.TextArea placeholder="Nhập chi tiết thông số máy chụp hoặc tương phản..." rows={2} />
                </Form.Item>

                <Form.Item name="isUrgent" valuePropName="checked">
                  <Checkbox>
                    <span style={{ color: 'red', fontWeight: 'bold' }}>Ca bệnh khẩn cấp (Cần báo ngay cho bác sĩ điều trị)</span>
                  </Checkbox>
                </Form.Item>

                <Divider />

                <div style={{ textAlign: 'right' }}>
                  <Space>
                    <Button 
                      icon={<SaveOutlined />} 
                      onClick={handleSaveDraft}
                      loading={saving}
                    >
                      Lưu nháp
                    </Button>
                    <Button 
                      type="primary" 
                      icon={<CheckOutlined />} 
                      onClick={handleApproveReport}
                      loading={saving}
                    >
                      Duyệt & Trả kết quả
                    </Button>
                  </Space>
                </div>
              </Form>
            </Card>
          ) : (
            <Card className="glass-panel" style={{ height: 'calc(100vh - 180px)', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
              <Empty 
                image={Empty.PRESENTED_IMAGE_SIMPLE}
                description="Chọn một ca chụp ở danh sách bên trái để bắt đầu đọc phim và trả kết quả chẩn đoán."
              />
            </Card>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default RadiologistDashboard;
