-- Seed 3 encounters for patientId 1 and doctorId 2/3
INSERT INTO encounters (id, encounter_number, patient_id, doctor_id, appointment_id, encounter_date, chief_complaint, history_of_present_illness, past_medical_history, diagnosis_summary, status, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'ENC-2026-00001', 1, 2, 1, '2026-06-25 09:30:00', 'Ho dai dẳng và sốt nhẹ kéo dài', 'Bệnh nhân bị ho khan khoảng 5 ngày nay, có sốt nhẹ về chiều', 'Chưa ghi nhận tiền sử bệnh lý nền đặc biệt', 'Viêm phế quản cấp tính', 'COMPLETED', NOW(), NOW(), 'doctor1', 'doctor1', 0),
(2, 'ENC-2026-00002', 1, 3, 2, '2026-06-28 14:15:00', 'Đau đầu và chóng mặt đột ngột', 'Đau nửa đầu bên trái kèm buồn nôn sau khi làm việc căng thẳng', 'Tiền sử huyết áp cao nhẹ', 'Đau đầu Migraine', 'COMPLETED', NOW(), NOW(), 'doctor2', 'doctor2', 0),
(3, 'ENC-2026-00003', 2, 2, 3, '2026-07-01 10:00:00', 'Đau bụng hạ sườn phải', 'Đau âm ỉ sau ăn nhiều đồ mỡ', 'Rối loạn tiêu hóa nhẹ', 'Viêm dạ dày cấp', 'IN_PROGRESS', NOW(), NOW(), 'doctor1', 'doctor1', 0);

-- Vital signs
INSERT INTO vital_signs (encounter_id, height_cm, weight_kg, bmi, temperature, pulse, respiratory_rate, systolic_bp, diastolic_bp, taken_at, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 170.00, 65.00, 22.49, 38.20, 85, 18, 120, 80, '2026-06-25 09:35:00', NOW(), NOW(), 'doctor1', 'doctor1', 0),
(2, 160.00, 52.00, 20.31, 36.80, 72, 16, 135, 85, '2026-06-28 14:20:00', NOW(), NOW(), 'doctor2', 'doctor2', 0),
(3, 175.00, 78.00, 25.47, 37.00, 80, 18, 125, 82, '2026-07-01 10:05:00', NOW(), NOW(), 'doctor1', 'doctor1', 0);

-- Diagnoses
INSERT INTO diagnoses (encounter_id, icd10_code, diagnosis_name, is_primary, notes, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'J20.9', 'Acute bronchitis, unspecified', TRUE, 'Viêm phế quản cấp tính thể nhẹ', NOW(), NOW(), 'doctor1', 'doctor1', 0),
(2, 'G43.909', 'Migraine, unspecified, not intractable, without status migrainosus', TRUE, 'Đau nửa đầu Migraine lành tính', NOW(), NOW(), 'doctor2', 'doctor2', 0),
(3, 'K29.70', 'Gastritis, unspecified, without bleeding', TRUE, 'Viêm dạ dày cấp nghi do chế độ ăn', NOW(), NOW(), 'doctor1', 'doctor1', 0);

-- Clinical Notes
INSERT INTO clinical_notes (encounter_id, note_type, content, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'SOAP', 'S: Bệnh nhân ho khan, ho nhiều về đêm.\nO: Họng đỏ nhẹ, phổi nghe rì rào phế nang êm dịu, không rale.\nA: Viêm phế quản cấp.\nP: Cho đơn thuốc giảm ho, kháng viêm, khuyên uống nhiều nước.', NOW(), NOW(), 'doctor1', 'doctor1', 0),
(2, 'SOAP', 'S: Đau đầu giật nhói theo nhịp mạch.\nO: Huyết áp lúc khám 135/85.\nA: Cơn Migraine cấp.\nP: Nghỉ ngơi phòng tối, uống thuốc giảm đau.', NOW(), NOW(), 'doctor2', 'doctor2', 0),
(3, 'SOAP', 'S: Đau âm ỉ thượng vị lan hạ sườn phải.\nO: Bụng mềm, ấn đau tức thượng vị.\nA: Theo dõi viêm dạ dày cấp.\nP: Đang thực hiện các xét nghiệm thăm dò.', NOW(), NOW(), 'doctor1', 'doctor1', 0);
