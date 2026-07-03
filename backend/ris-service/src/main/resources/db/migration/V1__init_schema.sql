CREATE TABLE imaging_modalities (
    id BIGSERIAL PRIMARY KEY,
    modality_code VARCHAR(30) UNIQUE NOT NULL,
    modality_name VARCHAR(255) NOT NULL,
    description TEXT,
    requires_contrast BOOLEAN DEFAULT FALSE,
    preparation_instructions TEXT,
    price NUMERIC(18,2) NOT NULL DEFAULT 0.00,
    contrast_price NUMERIC(18,2) NOT NULL DEFAULT 0.00,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE imaging_orders (
    id BIGSERIAL PRIMARY KEY,
    order_code VARCHAR(50) UNIQUE NOT NULL,
    encounter_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    modality_code VARCHAR(30) NOT NULL,
    body_part VARCHAR(100),
    clinical_indication TEXT,
    priority VARCHAR(30) DEFAULT 'ROUTINE',
    status VARCHAR(30) DEFAULT 'ORDERED',
    ordered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    scheduled_at TIMESTAMP,
    performed_at TIMESTAMP,
    completed_at TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL,
    CONSTRAINT chk_imaging_order_status CHECK (status IN ('ORDERED','SCHEDULED','IN_PROGRESS','COMPLETED','CANCELLED','REJECTED'))
);

CREATE TABLE imaging_studies (
    id BIGSERIAL PRIMARY KEY,
    imaging_order_id BIGINT NOT NULL,
    study_uid VARCHAR(255) UNIQUE NOT NULL,
    study_date TIMESTAMP,
    study_description TEXT,
    series_count INTEGER,
    image_count INTEGER,
    dicom_path VARCHAR(500),
    pacs_uid VARCHAR(255),
    storage_size BIGINT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE imaging_reports (
    id BIGSERIAL PRIMARY KEY,
    imaging_order_id BIGINT NOT NULL,
    radiologist_id BIGINT NOT NULL,
    report_content TEXT,
    impression TEXT,
    findings TEXT,
    recommendations TEXT,
    is_urgent BOOLEAN DEFAULT FALSE,
    report_status VARCHAR(30) DEFAULT 'DRAFT',
    validated_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL,
    CONSTRAINT chk_report_status CHECK (report_status IN ('DRAFT','PENDING','COMPLETED'))
);

CREATE INDEX idx_imaging_orders_encounter ON imaging_orders(encounter_id);
CREATE INDEX idx_imaging_orders_patient ON imaging_orders(patient_id);
CREATE INDEX idx_imaging_orders_status ON imaging_orders(status);
CREATE INDEX idx_imaging_orders_scheduled ON imaging_orders(scheduled_at);
CREATE INDEX idx_imaging_studies_order ON imaging_studies(imaging_order_id);
CREATE INDEX idx_imaging_reports_order ON imaging_reports(imaging_order_id);
