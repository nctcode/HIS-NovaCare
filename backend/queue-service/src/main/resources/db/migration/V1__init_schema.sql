CREATE TABLE IF NOT EXISTS queue_tickets (
    id              BIGSERIAL PRIMARY KEY,
    ticket_number   VARCHAR(50) UNIQUE NOT NULL,
    appointment_id  BIGINT,
    patient_id      BIGINT NOT NULL,
    doctor_id       BIGINT NOT NULL,
    priority        INTEGER NOT NULL DEFAULT 4,
    queue_status    VARCHAR(30) NOT NULL DEFAULT 'WAITING',
    called_time     TIMESTAMP,
    completed_time  TIMESTAMP,
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      VARCHAR(100),
    updated_by      VARCHAR(100),
    version         BIGINT DEFAULT 0 NOT NULL,

    CONSTRAINT chk_queue_status CHECK (
        queue_status IN ('WAITING','CALLED','IN_PROGRESS','COMPLETED','SKIPPED')
    ),
    CONSTRAINT chk_priority CHECK (
        priority BETWEEN 1 AND 4
    )
);

CREATE INDEX IF NOT EXISTS idx_queue_tickets_doctor_status 
    ON queue_tickets(doctor_id, queue_status);

CREATE INDEX IF NOT EXISTS idx_queue_tickets_patient 
    ON queue_tickets(patient_id);

CREATE INDEX IF NOT EXISTS idx_queue_tickets_appointment 
    ON queue_tickets(appointment_id);
