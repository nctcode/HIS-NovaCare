-- =========================================
-- Schedule Service - V2: Seed sample schedules
-- Note: doctor_id = 1 refers to default staff profile ID seeded in identity-service
-- =========================================

-- Lịch tuần hiện tại - bác sĩ 1, phòng 1 (sẽ khớp với seed data của master-data-service)
-- Ca sáng Thứ 2 đến Thứ 6 (2026-06-22 - 2026-06-26)
INSERT INTO doctor_schedules (doctor_id, room_id, work_date, start_time, end_time, max_patients, active)
VALUES
    (1, 1, '2026-06-23', '08:00', '12:00', 20, true),
    (1, 1, '2026-06-24', '08:00', '12:00', 20, true),
    (1, 1, '2026-06-25', '08:00', '12:00', 20, true),
    (1, 1, '2026-06-26', '08:00', '12:00', 20, true),
    (1, 1, '2026-06-27', '08:00', '12:00', 20, true);

-- Ca chiều Thứ 2, 4, 5
INSERT INTO doctor_schedules (doctor_id, room_id, work_date, start_time, end_time, max_patients, active)
VALUES
    (1, 1, '2026-06-23', '13:00', '17:00', 15, true),
    (1, 1, '2026-06-25', '13:00', '17:00', 15, true),
    (1, 1, '2026-06-26', '13:00', '17:00', 15, true);

-- Lịch tuần sau
INSERT INTO doctor_schedules (doctor_id, room_id, work_date, start_time, end_time, max_patients, active)
VALUES
    (1, 1, '2026-06-30', '08:00', '12:00', 20, true),
    (1, 1, '2026-07-01', '08:00', '12:00', 20, true),
    (1, 1, '2026-07-02', '08:00', '12:00', 20, true),
    (1, 1, '2026-07-03', '08:00', '12:00', 20, true),
    (1, 1, '2026-07-04', '08:00', '12:00', 20, true);
