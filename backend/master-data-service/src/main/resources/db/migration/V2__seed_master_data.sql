-- Seed Departments
INSERT INTO departments (code, name, description, active, created_at, created_by, version) VALUES
('KNT', 'Khoa Nội tổng quát', 'Chuyên khám và điều trị các bệnh nội khoa tổng quát', true, NOW(), 'system', 0),
('KNTT', 'Khoa Ngoại chấn thương', 'Phẫu thuật ngoại khoa và chấn thương chỉnh hình', true, NOW(), 'system', 0),
('KN', 'Khoa Nhi', 'Chăm sóc sức khỏe và điều trị bệnh cho trẻ em', true, NOW(), 'system', 0),
('KSP', 'Khoa Sản phụ khoa', 'Theo dõi thai sản, sinh nở và điều trị bệnh phụ khoa', true, NOW(), 'system', 0),
('KTM', 'Khoa Tim mạch', 'Chẩn đoán và điều trị bệnh lý tim mạch', true, NOW(), 'system', 0),
('KCC', 'Khoa Cấp cứu', 'Tiếp nhận và xử trí khẩn cấp các ca bệnh nặng 24/7', true, NOW(), 'system', 0);

-- Seed Rooms
INSERT INTO rooms (room_code, room_name, department_id, floor, active, created_at, created_by, version) VALUES
('P101', 'Phòng khám Nội 1', (SELECT id FROM departments WHERE code = 'KNT'), 'Tầng 1', true, NOW(), 'system', 0),
('P102', 'Phòng khám Nội 2', (SELECT id FROM departments WHERE code = 'KNT'), 'Tầng 1', true, NOW(), 'system', 0),
('P103', 'Phòng khám Ngoại 1', (SELECT id FROM departments WHERE code = 'KNTT'), 'Tầng 1', true, NOW(), 'system', 0),
('P201', 'Phòng khám Nhi 1', (SELECT id FROM departments WHERE code = 'KN'), 'Tầng 2', true, NOW(), 'system', 0),
('P202', 'Phòng khám Sản 1', (SELECT id FROM departments WHERE code = 'KSP'), 'Tầng 2', true, NOW(), 'system', 0),
('P105', 'Phòng Cấp cứu', (SELECT id FROM departments WHERE code = 'KCC'), 'Tầng 1', true, NOW(), 'system', 0);

-- Seed Specialties
INSERT INTO specialties (code, name, created_at, created_by, version) VALUES
('NOI', 'Nội khoa', NOW(), 'system', 0),
('NGOAI', 'Ngoại khoa', NOW(), 'system', 0),
('NHI', 'Nhi khoa', NOW(), 'system', 0),
('SAN', 'Sản phụ khoa', NOW(), 'system', 0),
('TIM_MACH', 'Tim mạch học', NOW(), 'system', 0);

-- Seed ICD-10 Codes
INSERT INTO icd10_codes (code, description, created_at, created_by, version) VALUES
('A09', 'Tiêu chảy và viêm dạ dày ruột có nguồn gốc nhiễm khuẩn', NOW(), 'system', 0),
('E11', 'Bệnh đái tháo đường không phụ thuộc insulin (Type 2)', NOW(), 'system', 0),
('I10', 'Bệnh tăng huyết áp vô căn (nguyên phát)', NOW(), 'system', 0),
('J06', 'Nhiễm khuẩn cấp tính đường hô hấp trên ở nhiều vị trí không xác định', NOW(), 'system', 0),
('M54', 'Đau lưng', NOW(), 'system', 0),
('K29', 'Viêm dạ dày và tá tràng', NOW(), 'system', 0),
('U07.1', 'Bệnh đường hô hấp cấp tính do virus SARS-CoV-2 (COVID-19)', NOW(), 'system', 0);

-- Seed Service Catalogs
INSERT INTO service_catalogs (service_code, service_name, price, active, created_at, created_by, version) VALUES
('DV-001', 'Khám lâm sàng thông thường', 150000.00, true, NOW(), 'system', 0),
('DV-002', 'Khám chuyên khoa y tế', 250000.00, true, NOW(), 'system', 0),
('DV-003', 'Xét nghiệm công thức máu toàn bộ (CBC)', 120000.00, true, NOW(), 'system', 0),
('DV-004', 'Siêu âm ổ bụng tổng quát màu', 300000.00, true, NOW(), 'system', 0),
('DV-005', 'Chụp X-quang ngực thẳng kỹ thuật số', 200000.00, true, NOW(), 'system', 0),
('DV-006', 'Điện tâm đồ ECG 12 đầu dò', 100000.00, true, NOW(), 'system', 0);
