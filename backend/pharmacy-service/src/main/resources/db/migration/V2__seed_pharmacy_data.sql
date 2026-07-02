INSERT INTO medicines (id, medicine_code, medicine_name, generic_name, unit, unit_price, cost_price, active, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'MED-00001', 'Paracetamol 500mg', 'Paracetamol', 'Viên', 1500.00, 800.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(2, 'MED-00002', 'Amoxicillin 500mg', 'Amoxicillin', 'Viên', 3500.00, 2000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(3, 'MED-00003', 'Ibuprofen 400mg', 'Ibuprofen', 'Viên', 2500.00, 1500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(4, 'MED-00004', 'Cetirizine 10mg', 'Cetirizine', 'Viên', 1800.00, 1000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(5, 'MED-00005', 'Metformin 850mg', 'Metformin', 'Viên', 4000.00, 2200.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(6, 'MED-00006', 'Atorvastatin 20mg', 'Atorvastatin', 'Viên', 8500.00, 5000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(7, 'MED-00007', 'Decolgen Forte', 'Paracetamol / Chlorpheniramine', 'Viên', 2000.00, 1100.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(8, 'MED-00008', 'Gaviscon Dual Action', 'Sodium alginate / Calcium carbonate', 'Gói', 12000.00, 7500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(9, 'MED-00009', 'Salbutamol Inhaler 100mcg', 'Salbutamol', 'Chai', 85000.00, 60000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(10, 'MED-00010', 'Omeprazole 20mg', 'Omeprazole', 'Viên', 3000.00, 1400.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(11, 'MED-00011', 'Vitamin C 500mg', 'Ascorbic Acid', 'Viên', 1000.00, 400.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0);

-- Inventory Batches
INSERT INTO inventory_batches (id, medicine_id, batch_no, quantity, remaining_quantity, unit_cost, manufacture_date, expiry_date, received_date, supplier, invoice_no, active, created_at, updated_at, created_by, updated_by, version)
VALUES
-- Paracetamol
(1, 1, 'BATCH-PARA-001', 1000, 800, 800.00, '2025-01-01', '2027-01-01', '2025-01-05', 'Dược phẩm TW1', 'INV-1001', TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(2, 1, 'BATCH-PARA-002', 500, 500, 850.00, '2025-06-01', '2027-06-01', '2025-06-05', 'Dược phẩm TW1', 'INV-1025', TRUE, NOW(), NOW(), 'admin', 'admin', 0),
-- Expired batch for Paracetamol to test cron/filter
(3, 1, 'BATCH-PARA-OLD', 200, 200, 700.00, '2024-01-01', '2026-01-01', '2024-01-05', 'Dược phẩm TW1', 'INV-0801', TRUE, NOW(), NOW(), 'admin', 'admin', 0),

-- Amoxicillin
(4, 2, 'BATCH-AMOX-001', 500, 450, 2000.00, '2025-02-01', '2026-08-01', '2025-02-10', 'Dược phẩm TW3', 'INV-2005', TRUE, NOW(), NOW(), 'admin', 'admin', 0),

-- Salbutamol
(5, 9, 'BATCH-SALB-001', 50, 48, 60000.00, '2025-03-01', '2027-03-01', '2025-03-15', 'Pharma Group', 'INV-3482', TRUE, NOW(), NOW(), 'admin', 'admin', 0),

-- Omeprazole (Low stock setup: only 20 remaining)
(6, 10, 'BATCH-OMEP-001', 200, 20, 1400.00, '2025-01-10', '2026-07-10', '2025-01-15', 'Dược phẩm TW3', 'INV-1192', TRUE, NOW(), NOW(), 'admin', 'admin', 0),

-- Gaviscon (Expiring soon: next 10 days)
(7, 8, 'BATCH-GAVI-EXP', 300, 150, 7500.00, '2024-07-15', '2026-07-15', '2024-07-20', 'Zuellig Pharma', 'INV-8871', TRUE, NOW(), NOW(), 'admin', 'admin', 0);

-- Inventory Transactions log for seeded batches
INSERT INTO inventory_transactions (id, medicine_id, batch_id, transaction_type, quantity_change, reference_id, reference_type, transaction_date, performed_by, notes, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 1, 1, 'RECEIVED', 1000, 1, 'BATCH', NOW() - INTERVAL '5 months', 'admin', 'Nhập kho lô hàng đầu tiên', NOW(), NOW(), 'admin', 'admin', 0),
(2, 1, 2, 'RECEIVED', 500, 2, 'BATCH', NOW() - INTERVAL '1 month', 'admin', 'Nhập bổ sung kho', NOW(), NOW(), 'admin', 'admin', 0),
(3, 1, 3, 'RECEIVED', 200, 3, 'BATCH', NOW() - INTERVAL '18 months', 'admin', 'Nhập kho lô thuốc cũ', NOW(), NOW(), 'admin', 'admin', 0),
(4, 2, 4, 'RECEIVED', 500, 4, 'BATCH', NOW() - INTERVAL '4 months', 'admin', 'Nhập kho Amoxicillin', NOW(), NOW(), 'admin', 'admin', 0),
(5, 9, 5, 'RECEIVED', 50, 5, 'BATCH', NOW() - INTERVAL '3 months', 'admin', 'Nhập kho thiết bị xịt', NOW(), NOW(), 'admin', 'admin', 0),
(6, 10, 6, 'RECEIVED', 200, 6, 'BATCH', NOW() - INTERVAL '5 months', 'admin', 'Nhập kho Omeprazole', NOW(), NOW(), 'admin', 'admin', 0),
(7, 8, 7, 'RECEIVED', 300, 7, 'BATCH', NOW() - INTERVAL '12 months', 'admin', 'Nhập kho Gaviscon gói', NOW(), NOW(), 'admin', 'admin', 0);

-- Adjust counts for remaining differences
INSERT INTO inventory_transactions (id, medicine_id, batch_id, transaction_type, quantity_change, reference_id, reference_type, transaction_date, performed_by, notes, created_at, updated_at, created_by, updated_by, version)
VALUES
(8, 1, 1, 'DISPENSED', -200, 1, 'PRESCRIPTION', NOW() - INTERVAL '2 days', 'pharmacist', 'Cấp phát thuốc thử nghiệm', NOW(), NOW(), 'admin', 'admin', 0),
(9, 2, 4, 'DISPENSED', -50, 2, 'PRESCRIPTION', NOW() - INTERVAL '1 day', 'pharmacist', 'Cấp phát thuốc thử nghiệm', NOW(), NOW(), 'admin', 'admin', 0),
(10, 9, 5, 'DISPENSED', -2, 3, 'PRESCRIPTION', NOW() - INTERVAL '1 day', 'pharmacist', 'Cấp phát thuốc thử nghiệm', NOW(), NOW(), 'admin', 'admin', 0),
(11, 10, 6, 'DISPENSED', -180, 4, 'PRESCRIPTION', NOW() - INTERVAL '10 days', 'pharmacist', 'Cấp phát số lượng lớn', NOW(), NOW(), 'admin', 'admin', 0),
(12, 8, 7, 'DISPENSED', -150, 5, 'PRESCRIPTION', NOW() - INTERVAL '5 days', 'pharmacist', 'Cấp phát lẻ', NOW(), NOW(), 'admin', 'admin', 0);

ALTER SEQUENCE medicines_id_seq RESTART WITH 12;
ALTER SEQUENCE inventory_batches_id_seq RESTART WITH 8;
ALTER SEQUENCE inventory_transactions_id_seq RESTART WITH 13;
