import React from 'react';
import { Select } from 'antd';
import './DoctorSelector.css';

const { Option } = Select;

export const DoctorSelector = ({ 
  value, 
  onChange, 
  doctors = [], 
  placeholder = 'Chọn bác sĩ', 
  style = {},
  allowClear = true 
}) => {
  return (
    <Select
      style={{ width: '100%', ...style }}
      placeholder={placeholder}
      allowClear={allowClear}
      value={value}
      onChange={onChange}
      className="custom-doctor-selector"
    >
      {doctors.map(d => (
        <Option key={d.profileId} value={d.profileId}>
          {d.fullName} ({d.department || 'Chưa phân khoa'})
        </Option>
      ))}
    </Select>
  );
};

export default DoctorSelector;
