-- Seed Patient Deposits
INSERT INTO patient_deposits (patient_id, encounter_id, deposit_amount, deposit_date, used_amount, refunded_amount, status, created_at, created_by, version)
VALUES
(1, NULL, 5000000.00, NOW() - INTERVAL '5 days', 0.00, 0.00, 'ACTIVE', NOW(), 'system', 0),
(2, NULL, 2000000.00, NOW() - INTERVAL '2 days', 0.00, 0.00, 'ACTIVE', NOW(), 'system', 0);

-- Seed Invoices
-- Invoice 1: Pending, Patient 1, Encounter 1
INSERT INTO invoices (invoice_no, patient_id, encounter_id, total_amount, insurance_amount, patient_payable, discount_amount, paid_amount, status, issued_date, due_date, notes, created_at, created_by, version)
VALUES
('INV-2026-00001', 1, 1, 150000.00, 0.00, 150000.00, 0.00, 0.00, 'PENDING', NOW() - INTERVAL '1 days', CURRENT_DATE + 30, 'Phí khám lâm sàng ngoại trú', NOW(), 'system', 0);

-- Invoice 2: Paid, Patient 2, Encounter 2
INSERT INTO invoices (invoice_no, patient_id, encounter_id, total_amount, insurance_amount, patient_payable, discount_amount, paid_amount, status, issued_date, due_date, notes, created_at, created_by, version)
VALUES
('INV-2026-00002', 2, 2, 270000.00, 54000.00, 216000.00, 0.00, 216000.00, 'PAID', NOW() - INTERVAL '3 days', CURRENT_DATE + 27, 'Hóa đơn kèm xét nghiệm (Bảo hiểm 80%)', NOW(), 'system', 0);

-- Seed Invoice Items
-- For Invoice 1
INSERT INTO invoice_items (invoice_id, service_code, service_name, quantity, unit_price, amount, reference_id, reference_type, created_at, created_by, version)
VALUES
((SELECT id FROM invoices WHERE invoice_no = 'INV-2026-00001'), 'DV-001', 'Khám lâm sàng thông thường', 1, 150000.00, 150000.00, 1, 'ENCOUNTER', NOW(), 'system', 0);

-- For Invoice 2
INSERT INTO invoice_items (invoice_id, service_code, service_name, quantity, unit_price, amount, reference_id, reference_type, created_at, created_by, version)
VALUES
((SELECT id FROM invoices WHERE invoice_no = 'INV-2026-00002'), 'DV-001', 'Khám lâm sàng thông thường', 1, 150000.00, 150000.00, 2, 'ENCOUNTER', NOW(), 'system', 0),
((SELECT id FROM invoices WHERE invoice_no = 'INV-2026-00002'), 'DV-003', 'Xét nghiệm công thức máu toàn bộ (CBC)', 1, 120000.00, 120000.00, 2, 'ENCOUNTER', NOW(), 'system', 0);

-- Seed Payments
-- For Invoice 2
INSERT INTO payments (invoice_id, payment_method, amount, reference_no, paid_at, performed_by, notes, created_at, created_by, version)
VALUES
((SELECT id FROM invoices WHERE invoice_no = 'INV-2026-00002'), 'CARD', 216000.00, 'TX-987654321', NOW() - INTERVAL '3 days', 'accountant', 'Thanh toán thẻ ngân hàng', NOW(), 'system', 0);
