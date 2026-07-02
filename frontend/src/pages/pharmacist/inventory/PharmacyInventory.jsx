import React, { useState, useEffect, useCallback } from 'react';
import { Card, Table, Tag, Space, Typography, Button, Modal, Form, Input, InputNumber, DatePicker, Select, Row, Col, Empty, Divider, notification, Drawer } from 'antd';
import { PlusOutlined, DatabaseOutlined, HistoryOutlined, ExclamationCircleOutlined, EyeOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { pharmacyApi } from '../../../api/pharmacyApi';
import './PharmacyInventory.css';

const { Title, Text } = Typography;
const { Option } = Select;

const PharmacyInventory = () => {
  const [inventoryList, setInventoryList] = useState([]);
  const [loading, setLoading] = useState(false);

  // Modal Stock intake
  const [receiveModalOpen, setReceiveModalOpen] = useState(false);
  const [receiveLoading, setReceiveLoading] = useState(false);
  const [form] = Form.useForm();

  // Drawer for batch details
  const [detailDrawerOpen, setDetailDrawerOpen] = useState(false);
  const [drawerLoading, setDrawerLoading] = useState(false);
  const [selectedMedicine, setSelectedMedicine] = useState(null);
  const [batchesList, setBatchesList] = useState([]);

  // Fetch all medicines inventory from backend
  const fetchInventory = useCallback(async () => {
    setLoading(true);
    try {
      const data = await pharmacyApi.getAllMedicines();
      setInventoryList(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Failed to fetch inventory', err);
      notification.error({
        message: 'Lỗi tải tồn kho',
        description: 'Không thể kết nối đến máy chủ để lấy thông tin tồn kho.'
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchInventory();
  }, [fetchInventory]);

  // Open details drawer
  const handleOpenDetails = async (record) => {
    setSelectedMedicine(record);
    setDetailDrawerOpen(true);
    setDrawerLoading(true);
    try {
      const data = await pharmacyApi.getMedicineInventory(record.medicineId);
      setBatchesList(Array.isArray(data) ? data : []);
    } catch (err) {
      console.error('Failed to load batches list', err);
      notification.error({
        message: 'Lỗi tải chi tiết lô',
        description: 'Không thể lấy thông tin chi tiết các lô hàng của thuốc này.'
      });
    } finally {
      setDrawerLoading(false);
    }
  };

  // Submit stock receiving
  const handleReceiveSubmit = async (values) => {
    setReceiveLoading(true);
    try {
      const payload = {
        medicineId: values.medicineId,
        batchNo: values.batchNo,
        quantity: parseInt(values.quantity),
        unitCost: BigDecimalOf(values.unitCost),
        manufactureDate: values.manufactureDate ? values.manufactureDate.format('YYYY-MM-DD') : null,
        expiryDate: values.expiryDate.format('YYYY-MM-DD'),
        receivedDate: values.receivedDate.format('YYYY-MM-DD'),
        supplier: values.supplier || '',
        invoiceNo: values.invoiceNo || ''
      };

      await pharmacyApi.receiveBatch(payload);

      notification.success({
        message: 'Nhập kho thành công',
        description: `Lô thuốc ${values.batchNo} đã được thêm vào kho.`
      });

      setReceiveModalOpen(false);
      form.resetFields();
      fetchInventory();
    } catch (err) {
      notification.error({
        message: 'Lỗi nhập kho',
        description: err.response?.data?.message || 'Có lỗi xảy ra trong quá trình nhập kho.'
      });
    } finally {
      setReceiveLoading(false);
    }
  };

  const BigDecimalOf = (val) => {
    return val ? parseFloat(val) : 0;
  };

  const columns = [
    {
      title: 'Mã thuốc',
      dataIndex: 'code',
      key: 'code',
      render: (text) => <Text strong className="code-text">{text}</Text>
    },
    {
      title: 'Tên thuốc học',
      dataIndex: 'name',
      key: 'name',
      render: (name) => <Text strong>{name}</Text>
    },
    {
      title: 'Đơn vị',
      dataIndex: 'unit',
      key: 'unit'
    },
    {
      title: 'Đơn giá bán',
      dataIndex: 'price',
      key: 'price',
      render: (p) => `${p?.toLocaleString('vi-VN')} đ`
    },
    {
      title: 'Tổng tồn kho',
      dataIndex: 'totalRemainingQuantity',
      key: 'totalRemainingQuantity',
      render: (qty) => {
        const isLow = qty < 50;
        return (
          <Space>
            <Text strong style={{ color: isLow ? '#ff4d4f' : '#52c41a' }}>{qty}</Text>
            {isLow && <Tag color="red">Tồn thấp</Tag>}
          </Space>
        );
      }
    },
    {
      title: 'Trạng thái hoạt động',
      dataIndex: 'active',
      key: 'active',
      render: (active) => active ? <Tag color="green">Đang bán</Tag> : <Tag color="red">Ngưng bán</Tag>
    },
    {
      title: 'Thao tác',
      key: 'actions',
      render: (_, record) => (
        <Button size="small" icon={<EyeOutlined />} onClick={() => handleOpenDetails(record)}>
          Chi tiết lô
        </Button>
      )
    }
  ];

  const drawerColumns = [
    {
      title: 'Số lô hàng',
      dataIndex: 'batchNo',
      key: 'batchNo',
      render: (text) => <Text strong>{text}</Text>
    },
    {
      title: 'Số lượng còn lại',
      dataIndex: 'remainingQuantity',
      key: 'remainingQuantity',
      render: (qty, record) => `${qty} / ${record.quantity}`
    },
    {
      title: 'Giá nhập',
      dataIndex: 'unitCost',
      key: 'unitCost',
      render: (cost) => cost ? `${cost?.toLocaleString('vi-VN')} đ` : 'N/A'
    },
    {
      title: 'Hạn sử dụng',
      dataIndex: 'expiryDate',
      key: 'expiryDate',
      render: (date) => {
        const isExpiring = dayjs(date).diff(dayjs(), 'day') < 30;
        return (
          <Space>
            <Text>{dayjs(date).format('DD/MM/YYYY')}</Text>
            {isExpiring && <Tag color="orange">Cận hạn</Tag>}
          </Space>
        );
      }
    },
    {
      title: 'Nhà cung cấp',
      dataIndex: 'supplier',
      key: 'supplier'
    }
  ];

  return (
    <div className="pharmacy-inventory-container">
      <div className="page-header-flex">
        <div>
          <Title level={3} className="page-title">Quản lý kho dược phẩm</Title>
          <Text type="secondary">Quản lý lô hàng, hạn sử dụng, giá nhập và thực hiện nghiệp vụ nhập kho thuốc mới.</Text>
        </div>
        <Button 
          type="primary" 
          icon={<PlusOutlined />} 
          size="large" 
          onClick={() => setReceiveModalOpen(true)}
          className="receive-btn"
        >
          Nhập kho lô thuốc mới
        </Button>
      </div>

      <Card className="glass-panel table-card shadow-sm">
        <Table
          columns={columns}
          dataSource={inventoryList}
          rowKey="medicineId"
          loading={loading}
          locale={{ emptyText: <Empty description="Không có thuốc nào trong hệ thống." /> }}
          pagination={{ pageSize: 10 }}
        />
      </Card>

      {/* Receive Stock Modal */}
      <Modal
        title={
          <div className="modal-header-title">
            <DatabaseOutlined /> <span>Khai báo nhập kho lô hàng mới</span>
          </div>
        }
        open={receiveModalOpen}
        onCancel={() => {
          setReceiveModalOpen(false);
          form.resetFields();
        }}
        footer={null}
        width={600}
        destroyOnClose
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleReceiveSubmit}
          initialValues={{ receivedDate: dayjs() }}
          className="receive-form"
        >
          <Row gutter={16}>
            <Col span={24}>
              <Form.Item
                name="medicineId"
                label="Chọn thuốc nhập kho"
                rules={[{ required: true, message: 'Vui lòng chọn thuốc nhập kho' }]}
              >
                <Select placeholder="Chọn thuốc..." showSearch optionFilterProp="children">
                  {inventoryList.map(item => (
                    <Option key={item.medicineId} value={item.medicineId}>
                      {item.name} ({item.unit}) - Mã: {item.code}
                    </Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="batchNo"
                label="Mã số lô hàng (Batch No)"
                rules={[{ required: true, message: 'Vui lòng nhập số lô' }]}
              >
                <Input placeholder="Ví dụ: BATCH-PARA-02" />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="quantity"
                label="Số lượng nhập"
                rules={[
                  { required: true, message: 'Nhập số lượng' },
                  { type: 'number', min: 1, message: 'Số lượng phải lớn hơn 0' }
                ]}
              >
                <InputNumber style={{ width: '100%' }} placeholder="Số lượng viên/gói..." />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="unitCost"
                label="Đơn giá nhập (đ/đơn vị)"
                rules={[{ required: true, message: 'Vui lòng nhập đơn giá nhập kho' }]}
              >
                <InputNumber style={{ width: '100%' }} min={0} placeholder="Giá nhập của 1 đơn vị..." />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="manufactureDate"
                label="Ngày sản xuất"
              >
                <DatePicker format="DD/MM/YYYY" style={{ width: '100%' }} />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="expiryDate"
                label="Hạn sử dụng"
                rules={[{ required: true, message: 'Vui lòng chọn hạn sử dụng' }]}
              >
                <DatePicker 
                  format="DD/MM/YYYY" 
                  style={{ width: '100%' }} 
                  disabledDate={(current) => current && current < dayjs().startOf('day')}
                />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item
                name="receivedDate"
                label="Ngày nhận hàng"
                rules={[{ required: true, message: 'Vui lòng chọn ngày nhận hàng' }]}
              >
                <DatePicker format="DD/MM/YYYY" style={{ width: '100%' }} />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item name="supplier" label="Nhà cung cấp">
                <Input placeholder="Tên công ty phân phối..." />
              </Form.Item>
            </Col>

            <Col span={12}>
              <Form.Item name="invoiceNo" label="Số hóa đơn (Invoice)">
                <Input placeholder="Ký hiệu hóa đơn chứng từ..." />
              </Form.Item>
            </Col>
          </Row>

          <div className="form-actions" style={{ display: 'flex', justifyContent: 'flex-end', marginTop: 16 }}>
            <Button onClick={() => setReceiveModalOpen(false)} style={{ marginRight: 8 }}>
              Hủy bỏ
            </Button>
            <Button type="primary" htmlType="submit" loading={receiveLoading}>
              Xác nhận Nhập kho
            </Button>
          </div>
        </Form>
      </Modal>

      {/* Details Drawer */}
      <Drawer
        title={
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <HistoryOutlined /> <span>Danh sách lô thuốc của {selectedMedicine?.name}</span>
          </div>
        }
        placement="right"
        width={750}
        onClose={() => setDetailDrawerOpen(false)}
        open={detailDrawerOpen}
      >
        {drawerLoading ? (
          <div style={{ textAlign: 'center', padding: '40px 0' }}>Đang tải thông tin lô...</div>
        ) : batchesList.length > 0 ? (
          <Table
            columns={drawerColumns}
            dataSource={batchesList}
            rowKey="id"
            pagination={false}
            size="small"
          />
        ) : (
          <Empty description="Hiện tại không có lô hàng nào khả dụng hoặc còn hạn của thuốc này." />
        )}
      </Drawer>
    </div>
  );
};

export default PharmacyInventory;
