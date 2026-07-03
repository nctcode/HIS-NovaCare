INSERT INTO notification_templates (template_code, name, channel, subject_template, body_template, variables, active, created_at, created_by, version)
VALUES 
('LAB_RESULT_READY_EMAIL', 'Kết quả xét nghiệm y khoa', 'EMAIL', 
 'Thông báo: Đã có kết quả xét nghiệm #${orderCode}', 
 '<html><body><h3>Kính chào quý khách,</h3><p>Yêu cầu xét nghiệm số hiệu <b>#${orderCode}</b> của bạn đã được duyệt hoàn tất tại phòng Lab.</p><p>Vui lòng đăng nhập ứng dụng NovaCare hoặc đến quầy đón tiếp để nhận phiếu kết quả chi tiết.</p><p>Trân trọng,<br>Phòng Xét nghiệm - NovaCare HIS</p></body></html>', 
 '["orderCode"]', TRUE, NOW(), 'system', 0),

('LAB_RESULT_READY_IN_APP', 'Kết quả xét nghiệm (In-app)', 'IN_APP', 
 'Kết quả xét nghiệm sẵn sàng', 
 'Yêu cầu xét nghiệm #${orderCode} của bạn đã có kết quả. Vui lòng kiểm tra mục Kết quả Xét nghiệm.', 
 '["orderCode"]', TRUE, NOW(), 'system', 0),

('IMAGING_RESULT_READY_EMAIL', 'Kết quả chẩn đoán hình ảnh', 'EMAIL', 
 'Thông báo: Đã có kết quả chẩn đoán hình ảnh #${orderCode}', 
 '<html><body><h3>Kính chào quý khách,</h3><p>Yêu cầu chụp chiếu/chẩn đoán hình ảnh số hiệu <b>#${orderCode}</b> (${modalityName}) của bạn đã được duyệt hoàn tất.</p><p><b>Kết luận:</b> ${impression}</p><p>Vui lòng truy cập cổng bệnh nhân để xem chi tiết phim và báo cáo kết quả.</p><p>Trân trọng,<br>Khoa Chẩn đoán hình ảnh - NovaCare HIS</p></body></html>', 
 '["orderCode", "modalityName", "impression"]', TRUE, NOW(), 'system', 0),

('IMAGING_RESULT_READY_IN_APP', 'Kết quả chẩn đoán hình ảnh (In-app)', 'IN_APP', 
 'Kết quả chẩn đoán hình ảnh sẵn sàng', 
 'Yêu cầu chụp ${modalityName} (#${orderCode}) của bạn đã có kết quả với kết luận: ${impression}.', 
 '["orderCode", "modalityName", "impression"]', TRUE, NOW(), 'system', 0),

('IMAGING_RESULT_READY_DOCTOR_IN_APP', 'Kết quả CĐHA cho Bác sĩ (In-app)', 'IN_APP', 
 'Kết quả chẩn đoán hình ảnh bệnh nhân', 
 'Yêu cầu CĐHA ${modalityName} (#${orderCode}) của bệnh nhân đã hoàn thành. Kết luận: ${impression}.', 
 '["orderCode", "modalityName", "impression"]', TRUE, NOW(), 'system', 0);
