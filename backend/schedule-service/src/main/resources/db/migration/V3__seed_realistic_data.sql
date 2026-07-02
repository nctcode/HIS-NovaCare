-- Ca sáng cho 5 bác sĩ trong 2 tuần tới (trừ Chủ Nhật)
INSERT INTO doctor_schedules (doctor_id, room_id, work_date, start_time, end_time, max_patients, active, version)
SELECT d.id, d.room, CURRENT_DATE + i, '08:00', '12:00', 20, true, 0
FROM generate_series(0, 13) AS i
CROSS JOIN (
    VALUES (1, 4), (2, 5), (3, 3), (4, 4), (5, 2)
) AS d(id, room)
WHERE EXTRACT(ISODOW FROM CURRENT_DATE + i) < 7;

-- Ca chiều cho 5 bác sĩ trong 2 tuần tới (trừ Chủ Nhật)
INSERT INTO doctor_schedules (doctor_id, room_id, work_date, start_time, end_time, max_patients, active, version)
SELECT d.id, d.room, CURRENT_DATE + i, '13:00', '17:00', 15, true, 0
FROM generate_series(0, 13) AS i
CROSS JOIN (
    VALUES (1, 4), (2, 5), (3, 3), (4, 4), (5, 2)
) AS d(id, room)
WHERE EXTRACT(ISODOW FROM CURRENT_DATE + i) < 7;

-- Seed lịch nghỉ cho các bác sĩ
INSERT INTO doctor_leaves (doctor_id, leave_date, reason, version) VALUES
(1, CURRENT_DATE + 5, 'Nghỉ phép thường niên', 0),
(2, CURRENT_DATE + 7, 'Đi hội thảo y khoa quốc tế', 0),
(3, CURRENT_DATE + 10, 'Nghỉ việc cá nhân', 0);

-- Vô hiệu hóa lịch làm việc trùng vào các ngày nghỉ phép
UPDATE doctor_schedules 
SET active = false 
WHERE (doctor_id = 1 AND work_date = CURRENT_DATE + 5)
   OR (doctor_id = 2 AND work_date = CURRENT_DATE + 7)
   OR (doctor_id = 3 AND work_date = CURRENT_DATE + 10);
