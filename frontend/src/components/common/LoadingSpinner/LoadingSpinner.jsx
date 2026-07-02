import React from 'react';
import { Spin } from 'antd';
import './LoadingSpinner.css';

export const LoadingSpinner = ({ tip = 'Đang tải...', size = 'large' }) => {
  return (
    <div className="loading-spinner-container">
      <Spin size={size} tip={tip} />
    </div>
  );
};

export default LoadingSpinner;
