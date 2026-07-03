INSERT INTO imaging_modalities (modality_code, modality_name, description, requires_contrast, preparation_instructions, price, contrast_price, active, created_at, created_by)
VALUES
('XRAY', 'Chụp X-Quang kỹ thuật số', 'Chụp X-quang thường quy ngực, xương khớp...', FALSE, 'Tháo bỏ đồ trang sức kim loại vùng chụp.', 150000.00, 0.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('CT_CONTRAST', 'Chụp CT-Scanner có cản quang', 'Chụp cắt lớp vi tính bụng, lồng ngực...', TRUE, 'Nhịn ăn ít nhất 4 giờ trước khi chụp. Ký cam kết sử dụng chất cản quang.', 1200000.00, 500000.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('CT_NO_CONTRAST', 'Chụp CT-Scanner không cản quang', 'Chụp cắt lớp vi tính sọ não, xoang...', FALSE, 'Không cần chuẩn bị đặc biệt.', 800000.00, 0.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('MRI_CONTRAST', 'Chụp cộng hưởng từ MRI có cản từ', 'Chụp cộng hưởng từ sọ não, cột sống...', TRUE, 'Nhịn ăn 4 giờ trước chụp. Không mang vật kim loại hoặc máy tạo nhịp tim.', 2200000.00, 800000.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('MRI_NO_CONTRAST', 'Chụp cộng hưởng từ MRI không cản từ', 'Chụp cộng hưởng từ cơ khớp, cột sống...', FALSE, 'Không mang vật dụng kim loại vào phòng chụp.', 1800000.00, 0.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('ULTRASOUND', 'Siêu âm 4D tổng quát', 'Siêu âm bụng, sản khoa, tuyến giáp...', FALSE, 'Nên nhịn tiểu đối với siêu âm tiểu khung.', 200000.00, 0.00, TRUE, CURRENT_TIMESTAMP, 'system'),
('MAMMOGRAPHY', 'Chụp X-Quang tuyến vú (Mammography)', 'Tầm soát ung thư vú...', FALSE, 'Không sử dụng lăn khử mùi hoặc phấn rôm vùng nách trước khi chụp.', 350000.00, 0.00, TRUE, CURRENT_TIMESTAMP, 'system');
