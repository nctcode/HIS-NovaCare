/**
 * @file demoAccounts.js
 * @description Định nghĩa danh sách các tài khoản mẫu cho việc kiểm thử và demo nhanh hệ thống
 */

export const DEMO_ACCOUNTS = [
  {
    username: 'admin',
    email: 'admin@novacare.vn',
    role: 'ADMIN',
    password: 'admin123',
    staffName: 'Quản trị hệ thống',
    color: '#FF4D4F', // Đỏ
    icon: 'CrownOutlined'
  },
  {
    username: 'doctor',
    email: 'doctor@novacare.vn',
    role: 'DOCTOR',
    password: '123456',
    staffName: 'BS. Nguyễn Văn An',
    department: 'Khoa Nội khoa',
    color: '#1677FF', // Xanh dương
    icon: 'MedicineBoxOutlined'
  },
  {
    username: 'nurse',
    email: 'nurse@novacare.vn',
    role: 'NURSE',
    password: '123456',
    staffName: 'ĐD. Trần Thị Hương',
    department: 'Khoa Ngoại khoa',
    color: '#52C41A', // Xanh lá
    icon: 'HeartOutlined'
  },
  {
    username: 'reception',
    email: 'reception@novacare.vn',
    role: 'RECEPTIONIST',
    password: '123456',
    staffName: 'Lễ tân Lê Văn Bình',
    color: '#FAAD14', // Cam
    icon: 'CustomerServiceOutlined'
  },
  {
    username: 'pharmacist',
    email: 'pharmacist@novacare.vn',
    role: 'PHARMACIST',
    password: '123456',
    staffName: 'DS. Phạm Thị Lan',
    department: 'Nhà thuốc',
    color: '#722ED1', // Tím
    icon: 'ContainerOutlined'
  },
  {
    username: 'accountant',
    email: 'accountant@novacare.vn',
    role: 'ACCOUNTANT',
    password: '123456',
    staffName: 'KT. Hoàng Văn Tài',
    department: 'Kế toán',
    color: '#13C2C2', // Xanh ngọc
    icon: 'DollarOutlined'
  },
  {
    username: 'labtech',
    email: 'labtech@novacare.vn',
    role: 'LAB_TECH',
    password: '123456',
    staffName: 'KTV. Ngô Thị Mỹ',
    department: 'Xét nghiệm',
    color: '#EB2F96', // Hồng
    icon: 'ExperimentOutlined'
  },
  {
    username: 'patient',
    email: 'patient@novacare.vn',
    role: 'PATIENT',
    password: '123456',
    staffName: 'Bệnh nhân mẫu',
    color: '#8C8C8C', // Xám
    icon: 'UserOutlined'
  }
];

export default DEMO_ACCOUNTS;
