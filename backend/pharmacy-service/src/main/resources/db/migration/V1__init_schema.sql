CREATE TABLE medicines (
    id BIGSERIAL PRIMARY KEY,
    medicine_code VARCHAR(50) UNIQUE NOT NULL,
    medicine_name VARCHAR(255) NOT NULL,
    generic_name VARCHAR(255),
    unit VARCHAR(50) NOT NULL,
    unit_price NUMERIC(18, 2) NOT NULL,
    cost_price NUMERIC(18, 2),
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE inventory_batches (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_no VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL,
    remaining_quantity INTEGER NOT NULL,
    unit_cost NUMERIC(18, 2),
    manufacture_date DATE,
    expiry_date DATE NOT NULL,
    received_date DATE NOT NULL,
    supplier VARCHAR(255),
    invoice_no VARCHAR(100),
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE dispense_records (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    pharmacist_id BIGINT NOT NULL,
    dispense_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE dispense_items (
    id BIGSERIAL PRIMARY KEY,
    dispense_record_id BIGINT NOT NULL REFERENCES dispense_records(id) ON DELETE CASCADE,
    prescription_item_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_id BIGINT NOT NULL REFERENCES inventory_batches(id),
    quantity_dispensed INTEGER NOT NULL,
    unit_price_at_dispense NUMERIC(18, 2) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

CREATE TABLE inventory_transactions (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL REFERENCES medicines(id),
    batch_id BIGINT REFERENCES inventory_batches(id),
    transaction_type VARCHAR(30) NOT NULL,
    quantity_change INTEGER NOT NULL,
    reference_id BIGINT,
    reference_type VARCHAR(50),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    performed_by VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

-- Indexes
CREATE INDEX idx_inv_batch_med ON inventory_batches(medicine_id);
CREATE INDEX idx_inv_batch_no ON inventory_batches(batch_no);
CREATE INDEX idx_inv_batch_expiry ON inventory_batches(expiry_date);
CREATE INDEX idx_inv_batch_active ON inventory_batches(active);

CREATE INDEX idx_dispense_presc ON dispense_records(prescription_id);
CREATE INDEX idx_dispense_pharm ON dispense_records(pharmacist_id);
CREATE INDEX idx_dispense_date ON dispense_records(dispense_date);

CREATE INDEX idx_dispense_item_rec ON dispense_items(dispense_record_id);
CREATE INDEX idx_dispense_item_presc ON dispense_items(prescription_item_id);
CREATE INDEX idx_dispense_item_batch ON dispense_items(batch_id);

CREATE INDEX idx_inv_tx_med ON inventory_transactions(medicine_id);
CREATE INDEX idx_inv_tx_batch ON inventory_transactions(batch_id);
CREATE INDEX idx_inv_tx_date ON inventory_transactions(transaction_date);
