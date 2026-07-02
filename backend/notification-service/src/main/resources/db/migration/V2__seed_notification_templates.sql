INSERT INTO notification_templates (template_code, name, channel, subject_template, body_template, variables, active, created_at, created_by, version)
VALUES 
('APPOINTMENT_CONFIRMATION_EMAIL', 'Xác nhận đặt lịch khám', 'EMAIL', 
 'Xác nhận lịch hẹn khám bệnh #${appointmentCode}', 
 '<html><body><h3>Kính chào ${patientName},</h3><p>Lịch hẹn khám bệnh của bạn đã được đặt thành công:</p><ul><li><b>Mã lịch hẹn:</b> ${appointmentCode}</li><li><b>Bác sĩ:</b> ${doctorName}</li><li><b>Thời gian:</b> ${slotTime} ngày ${appointmentDate}</li><li><b>Lý do khám:</b> ${reason}</li></ul><p>Trân trọng,<br>Ban quản trị NovaCare HIS</p></body></html>', 
 '["patientName", "doctorName", "appointmentDate", "slotTime", "appointmentCode", "reason"]', TRUE, NOW(), 'system', 0),

('APPOINTMENT_REMINDER_SMS', 'Nhắc lịch hẹn khám', 'SMS', 
 NULL, 
 'NovaCare HIS: Nhac nho lich hen ${appointmentCode} luc ${slotTime} ngay ${appointmentDate} voi BS ${doctorName}. Vui long den dung gio.', 
 '["patientName", "doctorName", "appointmentDate", "slotTime", "appointmentCode"]', TRUE, NOW(), 'system', 0),

('PRESCRIPTION_DISPENSED_EMAIL', 'Đơn thuốc đã cấp phát', 'EMAIL', 
 'Đơn thuốc #${prescriptionId} đã được cấp phát thành công', 
 '<html><body><h3>Kính chào quý khách,</h3><p>Đơn thuốc số hiệu <b>#${prescriptionId}</b> của bạn đã được cấp phát hoàn tất tại quầy Dược.</p><p>Tổng chi phí đơn thuốc: <b>${totalAmount} VND</b></p><p>Ghi chú dược sĩ: ${notes}</p><p>Trân trọng,<br>Khoa Dược - NovaCare HIS</p></body></html>', 
 '["prescriptionId", "dispenseRecordId", "totalAmount", "notes"]', TRUE, NOW(), 'system', 0),

('PRESCRIPTION_DISPENSED_IN_APP', 'Đơn thuốc cấp phát (In-app)', 'IN_APP', 
 'Đơn thuốc được cấp phát', 
 'Đơn thuốc #${prescriptionId} của bạn đã được cấp phát hoàn tất tại Kho Dược. Số tiền phát sinh: ${totalAmount} VND.', 
 '["prescriptionId", "totalAmount"]', TRUE, NOW(), 'system', 0),

('INVOICE_CREATED_EMAIL', 'Hóa đơn viện phí phát sinh', 'EMAIL', 
 'Hóa đơn viện phí mới #${invoiceNo} đã được tạo', 
 '<html><body><h3>Thông báo viện phí phát sinh,</h3><p>Hệ thống vừa phát hành hóa đơn viện phí mới số hiệu <b>#${invoiceNo}</b>.</p><p>Tổng chi phí: <b>${totalAmount} VND</b></p><p>Số tiền bệnh nhân cần nộp: <b>${patientPayable} VND</b></p><p>Vui lòng thanh toán tại quầy thu ngân hoặc ứng dụng NovaCare.</p><p>Trân trọng,<br>Phòng Tài chính - NovaCare HIS</p></body></html>', 
 '["invoiceNo", "totalAmount", "patientPayable"]', TRUE, NOW(), 'system', 0),

('INVOICE_CREATED_IN_APP', 'Hóa đơn phát sinh (In-app)', 'IN_APP', 
 'Hóa đơn viện phí mới được tạo', 
 'Hóa đơn viện phí mới #${invoiceNo} đã được phát hành với số tiền cần nộp: ${patientPayable} VND.', 
 '["invoiceNo", "patientPayable"]', TRUE, NOW(), 'system', 0),

('PAYMENT_RECEIVED_SMS', 'Xác nhận thanh toán viện phí', 'SMS', 
 NULL, 
 'NovaCare HIS: Xac nhan da nhan thanh toan ${amount} VND cho hoa don ${invoiceNo} qua phuong thuc ${paymentMethod}.', 
 '["invoiceNo", "amount", "paymentMethod"]', TRUE, NOW(), 'system', 0),

('PAYMENT_RECEIVED_IN_APP', 'Xác nhận thanh toán (In-app)', 'IN_APP', 
 'Thanh toán thành công', 
 'Thanh toán hóa đơn #${invoiceNo} thành công số tiền ${amount} VND qua phương thức ${paymentMethod}. Cảm ơn bạn!', 
 '["invoiceNo", "amount", "paymentMethod"]', TRUE, NOW(), 'system', 0);
