-- =====================================================================
-- V1: Init schema for his_appointment_db
-- =====================================================================

CREATE TABLE IF NOT EXISTS appointments (
    id              BIGSERIAL PRIMARY KEY,
    appointment_code VARCHAR(20) UNIQUE NOT NULL,
    patient_id      BIGINT NOT NULL,
    doctor_id       BIGINT NOT NULL,
    schedule_id     BIGINT,
    appointment_date DATE NOT NULL,
    slot_time       TIME NOT NULL,
    reason          VARCHAR(500),
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    version         BIGINT DEFAULT 0 NOT NULL,

    CONSTRAINT chk_appointment_status CHECK (
        status IN ('PENDING','CONFIRMED','CHECKED_IN','COMPLETED','CANCELLED','NO_SHOW')
    )
);

CREATE INDEX IF NOT EXISTS idx_appointments_patient
    ON appointments(patient_id);

CREATE INDEX IF NOT EXISTS idx_appointments_doctor_date
    ON appointments(doctor_id, appointment_date);

CREATE INDEX IF NOT EXISTS idx_appointments_status
    ON appointments(status);

CREATE INDEX IF NOT EXISTS idx_appointments_date
    ON appointments(appointment_date);
