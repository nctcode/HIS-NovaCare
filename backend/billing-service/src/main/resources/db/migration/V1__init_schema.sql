CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_no VARCHAR(50) UNIQUE NOT NULL,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    total_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    insurance_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    patient_payable NUMERIC(18,2) DEFAULT 0 NOT NULL,
    discount_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    paid_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    issued_date TIMESTAMP NOT NULL,
    due_date DATE,
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL,
    CONSTRAINT chk_invoice_status CHECK (status IN ('PENDING','PARTIAL','PAID','CANCELLED','OVERDUE'))
);

CREATE TABLE invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    service_code VARCHAR(50) NOT NULL,
    service_name VARCHAR(255) NOT NULL,
    quantity INTEGER DEFAULT 1 NOT NULL,
    unit_price NUMERIC(18,2) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    reference_id BIGINT,
    reference_type VARCHAR(50),
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES invoices(id),
    payment_method VARCHAR(30) NOT NULL,
    amount NUMERIC(18,2) NOT NULL,
    reference_no VARCHAR(100),
    paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    performed_by VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL,
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH','CARD','INSURANCE','TRANSFER','BANKING'))
);

CREATE TABLE patient_deposits (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    deposit_amount NUMERIC(18,2) NOT NULL,
    deposit_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    used_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    refunded_amount NUMERIC(18,2) DEFAULT 0 NOT NULL,
    status VARCHAR(30) DEFAULT 'ACTIVE',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL,
    CONSTRAINT chk_deposit_status CHECK (status IN ('ACTIVE','USED','REFUNDED','CANCELLED'))
);

-- CREATE INDEXES
CREATE INDEX idx_invoices_patient ON invoices(patient_id);
CREATE INDEX idx_invoices_encounter ON invoices(encounter_id);
CREATE INDEX idx_invoices_status ON invoices(status);
CREATE INDEX idx_invoices_issued_date ON invoices(issued_date);
CREATE INDEX idx_invoice_items_invoice ON invoice_items(invoice_id);
CREATE INDEX idx_payments_invoice ON payments(invoice_id);
CREATE INDEX idx_deposits_patient ON patient_deposits(patient_id);
