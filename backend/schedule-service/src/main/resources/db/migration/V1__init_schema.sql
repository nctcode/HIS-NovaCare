-- =========================================
-- Schedule Service - V1: Schema initialization
-- =========================================

CREATE TABLE doctor_schedules (
    id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    room_id BIGINT,
    work_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    max_patients INTEGER DEFAULT 20 NOT NULL,
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE INDEX idx_doctor_schedules_doctor_id ON doctor_schedules(doctor_id);
CREATE INDEX idx_doctor_schedules_work_date ON doctor_schedules(work_date);
CREATE INDEX idx_doctor_schedules_doctor_date ON doctor_schedules(doctor_id, work_date);

CREATE TABLE doctor_leaves (
    id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    leave_date DATE NOT NULL,
    reason TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE INDEX idx_doctor_leaves_doctor_id ON doctor_leaves(doctor_id);
CREATE INDEX idx_doctor_leaves_leave_date ON doctor_leaves(leave_date);
CREATE UNIQUE INDEX idx_doctor_leaves_doctor_date ON doctor_leaves(doctor_id, leave_date);
