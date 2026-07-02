import React from 'react';
import { Form, DatePicker, Input } from 'antd';
import './LeaveRequestForm.css';

export const LeaveRequestForm = ({ form, onFinish }) => {
  return (
    <Form form={form} layout="vertical" onFinish={onFinish} style={{ marginTop: 16 }} className="custom-leave-request-form">
      <Form.Item
        name="leaveDate"
        label="Ngày đăng ký nghỉ"
        rules={[{ required: true, message: 'Vui lòng chọn ngày nghỉ!' }]}
      >
        <DatePicker style={{ width: '100%' }} format="DD/MM/YYYY" />
      </Form.Item>

      <Form.Item
        name="reason"
        label="Lý do nghỉ phép"
        rules={[{ required: true, message: 'Vui lòng nhập lý do nghỉ phép!' }]}
      >
        <Input.TextArea rows={4} placeholder="Ví dụ: Đi công tác học tập chuyên đề..." />
      </Form.Item>
    </Form>
  );
};

export default LeaveRequestForm;
