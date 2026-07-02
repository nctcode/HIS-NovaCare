INSERT INTO prescriptions (id, prescription_no, encounter_id, patient_id, doctor_id, status, issued_at, notes, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'RX-2026-00001', 1, 1, 1, 'PENDING', NOW() - INTERVAL '2 days', 'Uống sau khi ăn no', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days', 'doctor_username', 'doctor_username', 0),
(2, 'RX-2026-00002', 2, 1, 1, 'DISPENSED', NOW() - INTERVAL '1 day', 'Liên hệ dược sĩ nếu bị kích ứng dạ dày', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day', 'doctor_username', 'doctor_username', 0),
(3, 'RX-2026-00003', 3, 1, 1, 'PENDING', NOW(), 'Dùng thuốc đều đặn vào buổi sáng', NOW(), NOW(), 'doctor_username', 'doctor_username', 0);

INSERT INTO prescription_items (id, prescription_id, medicine_id, dosage, frequency, duration_days, quantity, instructions, is_substitute_allowed, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 1, 1, '500mg', '2 lần/ngày', 5, 10, 'Uống 1 viên vào sáng và 1 viên vào tối sau ăn', TRUE, NOW(), NOW(), 'doctor_username', 'doctor_username', 0),
(2, 1, 2, '500mg', '3 lần/ngày', 7, 21, 'Uống cách nhau 8 tiếng, uống đủ liều', FALSE, NOW(), NOW(), 'doctor_username', 'doctor_username', 0),
(3, 2, 3, '400mg', '1 lần/ngày', 3, 3, 'Chỉ uống khi đau nhức nhiều', TRUE, NOW(), NOW(), 'doctor_username', 'doctor_username', 0),
(4, 3, 5, '850mg', '2 lần/ngày', 30, 60, 'Uống trong bữa ăn', FALSE, NOW(), NOW(), 'doctor_username', 'doctor_username', 0),
(5, 3, 6, '20mg', '1 lần/ngày', 30, 30, 'Uống vào buổi tối trước khi đi ngủ', TRUE, NOW(), NOW(), 'doctor_username', 'doctor_username', 0);

SELECT setval('prescriptions_id_seq', (SELECT MAX(id) FROM prescriptions));
SELECT setval('prescription_items_id_seq', (SELECT MAX(id) FROM prescription_items));
