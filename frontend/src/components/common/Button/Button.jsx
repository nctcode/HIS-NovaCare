import React from 'react';
import { Button as AntdButton } from 'antd';
import './Button.css';

export const Button = ({ children, className = '', ...props }) => {
  return (
    <AntdButton className={`custom-button ${className}`} {...props}>
      {children}
    </AntdButton>
  );
};

export default Button;
