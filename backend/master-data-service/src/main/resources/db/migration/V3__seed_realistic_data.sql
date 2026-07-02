-- Expansion of Rooms for Departments
INSERT INTO rooms (room_code, room_name, department_id, floor, active, created_at, created_by, version) VALUES
('P104', 'Phòng khám Nội 3', (SELECT id FROM departments WHERE code = 'KNT'), 'Tầng 1', true, NOW(), 'system', 0),
('P203', 'Phòng khám Nhi 2', (SELECT id FROM departments WHERE code = 'KN'), 'Tầng 2', true, NOW(), 'system', 0),
('P204', 'Phòng khám Sản 2', (SELECT id FROM departments WHERE code = 'KSP'), 'Tầng 2', true, NOW(), 'system', 0),
('P205', 'Phòng khám Tim mạch 1', (SELECT id FROM departments WHERE code = 'KTM'), 'Tầng 2', true, NOW(), 'system', 0),
('P206', 'Phòng khám Tim mạch 2', (SELECT id FROM departments WHERE code = 'KTM'), 'Tầng 2', true, NOW(), 'system', 0),
('P106', 'Phòng Cấp cứu chuyên sâu', (SELECT id FROM departments WHERE code = 'KCC'), 'Tầng 1', true, NOW(), 'system', 0);

-- Seeding more ICD-10 Codes (to reach 20+ codes)
INSERT INTO icd10_codes (code, description, created_at, created_by, version) VALUES
('J01', 'Viêm xoang cấp tính', NOW(), 'system', 0),
('J18', 'Viêm phổi, tác nhân không xác định', NOW(), 'system', 0),
('K35', 'Viêm ruột thừa cấp tính', NOW(), 'system', 0),
('K30', 'Chứng khó tiêu (Khó tiêu chức năng)', NOW(), 'system', 0),
('Z34', 'Giám sát thai nghén bình thường', NOW(), 'system', 0),
('M17', 'Thoái hóa khớp gối (Hư khớp gối)', NOW(), 'system', 0),
('M25', 'Đau khớp ở các vị trí khác', NOW(), 'system', 0),
('N39', 'Rối loạn khác của hệ tiết niệu (Viêm đường tiết niệu)', NOW(), 'system', 0),
('G44', 'Hội chứng đau đầu khác (Đau đầu căng thẳng/vô căn)', NOW(), 'system', 0),
('H10', 'Viêm kết mạc cấp tính', NOW(), 'system', 0),
('K21', 'Bệnh trào ngược dạ dày - thực quản (GERD)', NOW(), 'system', 0),
('L20', 'Viêm da cơ địa', NOW(), 'system', 0),
('E03', 'Suy giáp khác (Nhược giáp)', NOW(), 'system', 0),
('I25', 'Bệnh tim thiếu máu cục bộ mạn tính', NOW(), 'system', 0),
('F41', 'Rối loạn lo âu lan tỏa', NOW(), 'system', 0);

-- Seeding more Service Catalogs (to reach 15+ services)
INSERT INTO service_catalogs (service_code, service_name, price, active, created_at, created_by, version) VALUES
('DV-007', 'Chụp cộng hưởng từ MRI không tiêm cản quang', 1500000.00, true, NOW(), 'system', 0),
('DV-008', 'Chụp cắt lớp vi tính CT-Scanner vùng đầu/cổ', 1000000.00, true, NOW(), 'system', 0),
('DV-009', 'Xét nghiệm nước tiểu toàn bộ 10 thông số', 50000.00, true, NOW(), 'system', 0),
('DV-010', 'Xét nghiệm sinh hóa máu (Glucose, Ure, Creatinin)', 150000.00, true, NOW(), 'system', 0),
('DV-011', 'Nội soi dạ dày tá tràng không gây mê', 600000.00, true, NOW(), 'system', 0),
('DV-012', 'Nội soi đại trực tràng ống mềm gây mê', 1500000.00, true, NOW(), 'system', 0),
('DV-013', 'Tiêm/truyền tĩnh mạch thông thường', 50000.00, true, NOW(), 'system', 0),
('DV-014', 'Rửa vết thương/thay băng thường dưới 15cm', 70000.00, true, NOW(), 'system', 0),
('DV-015', 'Điện não đồ EEG thường quy', 200000.00, true, NOW(), 'system', 0);
