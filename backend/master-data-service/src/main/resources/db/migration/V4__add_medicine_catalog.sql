CREATE TABLE medicines (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    price NUMERIC(18, 2) NOT NULL,
    active BOOLEAN DEFAULT TRUE NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0 NOT NULL
);

INSERT INTO medicines (id, code, name, unit, price, active, created_at, updated_at, created_by, updated_by, version)
VALUES
(1, 'MED-00001', 'Paracetamol 500mg', 'Viên', 1500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(2, 'MED-00002', 'Amoxicillin 500mg', 'Viên', 3500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(3, 'MED-00003', 'Ibuprofen 400mg', 'Viên', 2500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(4, 'MED-00004', 'Cetirizine 10mg', 'Viên', 1800.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(5, 'MED-00005', 'Metformin 850mg', 'Viên', 4000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(6, 'MED-00006', 'Atorvastatin 20mg', 'Viên', 8500.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(7, 'MED-00007', 'Decolgen Forte', 'Viên', 2000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0),
(8, 'MED-00008', 'Gaviscon Dual Action', 'Gói', 12000.00, TRUE, NOW(), NOW(), 'admin', 'admin', 0);
