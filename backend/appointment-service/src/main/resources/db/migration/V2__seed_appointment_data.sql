-- =====================================================================
-- V2: Seed sample appointment data
-- =====================================================================

INSERT INTO appointments (
    appointment_code, patient_id, doctor_id, schedule_id,
    appointment_date, slot_time, reason, status,
    created_at, created_by, version
) VALUES
(
    'AP-2026-00001', 1, 1, 1,
    CURRENT_DATE, '08:00:00', 'Khám sức khỏe định kỳ', 'CONFIRMED',
    CURRENT_TIMESTAMP, 'receptionist', 0
),
(
    'AP-2026-00002', 2, 2, 2,
    CURRENT_DATE, '09:00:00', 'Đau đầu và chóng mặt kéo dài', 'CHECKED_IN',
    CURRENT_TIMESTAMP, 'receptionist', 0
),
(
    'AP-2026-00003', 1, 3, 3,
    CURRENT_DATE + 1, '10:00:00', 'Khám lại tim mạch', 'PENDING',
    CURRENT_TIMESTAMP, 'patient', 0
),
(
    'AP-2026-00004', 3, 1, 1,
    CURRENT_DATE + 2, '08:30:00', 'Tư vấn dinh dưỡng chuyên sâu', 'CONFIRMED',
    CURRENT_TIMESTAMP, 'receptionist', 0
),
(
    'AP-2026-00005', 4, 4, 4,
    CURRENT_DATE - 1, '14:00:00', 'Khám mắt định kỳ', 'COMPLETED',
    CURRENT_TIMESTAMP, 'doctor', 0
),
(
    'AP-2026-00006', 5, 2, 2,
    CURRENT_DATE - 2, '15:30:00', 'Kiểm tra đường huyết', 'NO_SHOW',
    CURRENT_TIMESTAMP, 'system', 0
);
