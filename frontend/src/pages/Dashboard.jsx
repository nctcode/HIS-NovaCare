import React, { useState, useEffect } from 'react';
import axiosClient from '../api/axiosClient';
import { Users, CalendarCheck, TrendingUp, AlertCircle } from 'lucide-react';
import './Dashboard.css';

const Dashboard = () => {
  const [stats, setStats] = useState([
    { title: 'Tổng bệnh nhân', value: '1,248', icon: <Users />, color: 'var(--primary-color)' },
    { title: 'Lịch hẹn hôm nay', value: '42', icon: <CalendarCheck />, color: 'var(--success-color)' },
    { title: 'Bệnh nhân mới', value: '+15%', icon: <TrendingUp />, color: 'var(--secondary-color)' },
    { title: 'Cần chú ý', value: '5', icon: <AlertCircle />, color: 'var(--danger-color)' },
  ]);

  // Ví dụ gọi API (sẽ báo lỗi nếu chưa có API thực tế, nhưng cho thấy cấu trúc gọi API)
  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        // const response = await axiosClient.get('/dashboard/stats');
        // setStats(response.data);
      } catch (error) {
        console.error("Lỗi khi tải dữ liệu tổng quan:", error);
      }
    };
    fetchDashboardData();
  }, []);

  return (
    <div className="dashboard">
      <div className="dashboard-header">
        <h1>Tổng quan Bệnh viện</h1>
        <p>Cập nhật số liệu mới nhất ngày hôm nay.</p>
      </div>

      <div className="stats-grid">
        {stats.map((stat, index) => (
          <div className="stat-card glass-panel" key={index}>
            <div className="stat-icon" style={{ backgroundColor: `${stat.color}15`, color: stat.color }}>
              {stat.icon}
            </div>
            <div className="stat-info">
              <h3>{stat.title}</h3>
              <p className="stat-value">{stat.value}</p>
            </div>
          </div>
        ))}
      </div>

      <div className="dashboard-content">
        <div className="chart-section glass-panel">
          <h2>Thống kê lượt khám (Mô phỏng)</h2>
          <div className="placeholder-chart">
            {/* Chỗ này sau này có thể gắn Recharts hoặc Chart.js */}
            <div className="bar" style={{ height: '60%' }}></div>
            <div className="bar" style={{ height: '80%' }}></div>
            <div className="bar" style={{ height: '40%' }}></div>
            <div className="bar" style={{ height: '90%' }}></div>
            <div className="bar" style={{ height: '70%' }}></div>
          </div>
        </div>

        <div className="recent-appointments glass-panel">
          <h2>Lịch hẹn sắp tới</h2>
          <ul className="appointment-list">
            {[1, 2, 3].map((i) => (
              <li key={i} className="appointment-item">
                <div className="time">09:00 AM</div>
                <div className="details">
                  <h4>Bệnh nhân Nguyễn Văn B</h4>
                  <p>Khám tổng quát</p>
                </div>
                <button className="btn btn-primary" style={{ padding: '6px 12px', fontSize: '0.8rem' }}>
                  Chi tiết
                </button>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
