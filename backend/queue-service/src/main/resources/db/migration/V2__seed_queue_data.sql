-- =====================================================================
-- V2: Seed sample queue tickets
-- =====================================================================

INSERT INTO queue_tickets (
    ticket_number, appointment_id, patient_id, doctor_id,
    priority, queue_status, created_at, created_by, version
) VALUES
(
    -- Normal ticket waiting
    'Q-20260701-00001', 1, 1, 1,
    4, 'WAITING', CURRENT_TIMESTAMP - INTERVAL '15 minutes', 'receptionist', 0
),
(
    -- Appointment ticket waiting (higher priority)
    'Q-20260701-00002', 3, 2, 1,
    3, 'WAITING', CURRENT_TIMESTAMP - INTERVAL '10 minutes', 'receptionist', 0
),
(
    -- Emergency ticket waiting (highest priority)
    'Q-20260701-00003', null, 3, 1,
    1, 'WAITING', CURRENT_TIMESTAMP - INTERVAL '5 minutes', 'receptionist', 0
),
(
    -- Already completed exam
    'Q-20260701-00004', 5, 4, 1,
    3, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '30 minutes', 'receptionist', 0
);
