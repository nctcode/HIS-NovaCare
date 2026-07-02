import React from 'react';
import { Input as AntdInput } from 'antd';
import './Input.css';

export const Input = ({ className = '', ...props }) => {
  return <AntdInput className={`custom-input ${className}`} {...props} />;
};

export default Input;
