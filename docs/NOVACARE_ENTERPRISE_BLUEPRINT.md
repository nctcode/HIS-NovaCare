# NOVACARE HIS ENTERPRISE BLUEPRINT

## Version 1.0

### Enterprise Hospital Information System Architecture

---

# 1. PROJECT VISION

## 1.1 Project Name

NovaCare HIS

(Hospital Information System)

---

## 1.2 Vision

NovaCare là hệ thống quản lý bệnh viện được xây dựng theo kiến trúc Enterprise Microservices nhằm số hóa toàn bộ quy trình vận hành của:

* Phòng khám đa khoa
* Bệnh viện tư nhân
* Trung tâm y tế
* Chuỗi phòng khám

Hệ thống phải có khả năng mở rộng từ:

```text
Phòng khám nhỏ
    ↓
Phòng khám đa khoa
    ↓
Bệnh viện quy mô vừa
    ↓
Hospital Network
```

---

## 1.3 Core Principles

### Domain Driven Design

Phân chia nghiệp vụ rõ ràng.

---

### Event Driven Architecture

Các service giao tiếp thông qua RabbitMQ.

---

### API First

Mọi chức năng phải được cung cấp qua API.

---

### Security First

RBAC + JWT + Audit Logging.

---

### AI Ready

Sẵn sàng tích hợp AI Support Layer.

---

# 2. BUSINESS ARCHITECTURE

## 2.1 Hospital Business Domains

```mermaid
graph TD

A[Identity Domain]

B[Patient Domain]

C[Appointment Domain]

D[Clinical Domain]

E[Laboratory Domain]

F[Radiology Domain]

G[Pharmacy Domain]

H[Billing Domain]

I[Inventory Domain]

J[Notification Domain]

K[Analytics Domain]

L[AI Domain]

A --> B

B --> C

C --> D

D --> E

D --> F

D --> G

G --> H

H --> J

D --> K

K --> L
```

---

## 2.2 Patient Journey

```mermaid
flowchart LR

A[Register]

--> B[Profile Setup]

--> C[Book Appointment]

--> D[Check In]

--> E[Vital Signs]

--> F[Doctor Consultation]

--> G[Diagnosis]

--> H[Lab / Imaging]

--> I[Prescription]

--> J[Billing]

--> K[Pharmacy]

--> L[Follow Up]
```

---

# 3. SYSTEM ACTORS

## 3.1 ADMIN

Purpose:

Quản trị hệ thống.

Responsibilities:

* User Management
* Staff Management
* Department Management
* Room Management
* Service Catalog
* Medicine Catalog
* Reports
* Configuration

---

## 3.2 RECEPTIONIST

Purpose:

Tiếp nhận bệnh nhân.

Responsibilities:

* Register Patient
* Search Patient
* Appointment Management
* Check-In
* Queue Control

---

## 3.3 DOCTOR

Purpose:

Khám và điều trị.

Responsibilities:

* Schedule
* Encounter
* Diagnosis
* Prescription
* Lab Orders
* Imaging Orders

---

## 3.4 NURSE

Purpose:

Hỗ trợ điều trị.

Responsibilities:

* Vital Signs
* Queue
* Medication Administration
* Observation Notes

---

## 3.5 LAB_TECH

Purpose:

Xét nghiệm.

Responsibilities:

* Sample Collection
* Result Entry
* Result Validation

---

## 3.6 RADIOLOGY_TECH

Purpose:

Chẩn đoán hình ảnh.

Responsibilities:

* Imaging Execution
* Upload Results

---

## 3.7 PHARMACIST

Purpose:

Cấp phát thuốc.

Responsibilities:

* Dispensing
* Inventory
* Batch Tracking

---

## 3.8 ACCOUNTANT

Purpose:

Tài chính.

Responsibilities:

* Billing
* Payment
* Insurance

---

## 3.9 PATIENT

Purpose:

Khách hàng.

Responsibilities:

* Register
* Appointment
* Medical Records
* Payments

---

# 4. RBAC MATRIX

| Module             | Admin | Receptionist | Doctor | Nurse | Pharmacist | Accountant | Patient |
| ------------------ | ----- | ------------ | ------ | ----- | ---------- | ---------- | ------- |
| User Management    | CRUD  | -            | -      | -     | -          | -          | -       |
| Staff Management   | CRUD  | R            | -      | -     | -          | -          | -       |
| Patient Management | CRUD  | CRUD         | R      | R     | R          | R          | Self    |
| Appointment        | CRUD  | CRUD         | R      | R     | -          | -          | CRUD    |
| Schedule           | CRUD  | R            | Self   | -     | -          | -          | -       |
| Queue              | R     | CRUD         | R      | CRUD  | -          | -          | View    |
| Encounter          | R     | -            | CRUD   | R     | -          | -          | View    |
| Prescription       | R     | -            | CRUD   | R     | Dispense   | -          | View    |
| Laboratory         | R     | -            | Order  | R     | -          | -          | View    |
| Radiology          | R     | -            | Order  | -     | -          | -          | View    |
| Billing            | R     | R            | -      | -     | -          | CRUD       | View    |
| Inventory          | CRUD  | -            | -      | -     | CRUD       | -          | -       |
| Reports            | CRUD  | R            | R      | R     | R          | R          | -       |

---

# 5. ENTERPRISE MODULE LANDSCAPE

```mermaid
graph TB

subgraph Foundation

IAM[Identity Service]

MASTER[Master Data Service]

NOTI[Notification Service]

end

subgraph PatientJourney

PATIENT[Patient Service]

SCHEDULE[Schedule Service]

APPOINTMENT[Appointment Service]

QUEUE[Queue Service]

end

subgraph Clinical

EMR[EMR Service]

LAB[LIS Service]

RAD[RIS Service]

end

subgraph Treatment

PHARMACY[Pharmacy Service]

INVENTORY[Inventory Service]

end

subgraph Financial

BILLING[Billing Service]

INSURANCE[Insurance Service]

end

subgraph Intelligence

REPORT[Report Service]

AI[AI Service]

end
```

---

# 6. MICROSERVICE ARCHITECTURE

```mermaid
graph TD

CLIENT[React SPA]

CLIENT --> GATEWAY

GATEWAY --> IDENTITY

GATEWAY --> PATIENT

GATEWAY --> APPOINTMENT

GATEWAY --> QUEUE

GATEWAY --> EMR

GATEWAY --> LAB

GATEWAY --> RIS

GATEWAY --> PHARMACY

GATEWAY --> BILLING

IDENTITY --> RABBITMQ

PATIENT --> RABBITMQ

APPOINTMENT --> RABBITMQ

EMR --> RABBITMQ

LAB --> RABBITMQ

RIS --> RABBITMQ

PHARMACY --> RABBITMQ

BILLING --> RABBITMQ
```

---

# 7. MODULE PRIORITY

## PHASE 1

Foundation

Current Status: Completed

Services:
* Identity
* Patient
* Gateway
* Discovery
* RabbitMQ

---

## PHASE 2

Operational Workflow

Current Status: Completed

Services:
* Master Data
* Schedule
* Appointment
* Queue

Goal: Patient Booking Journey

---

## PHASE 3

Clinical Workflow

Current Status: Completed

Services:
* EMR
* Encounter
* Diagnosis
* Vital Signs
* Prescription

Goal: Outpatient HIS

---

## PHASE 4

Treatment Workflow

Current Status: In Progress (Pharmacy & Inventory Completed)

Services:
* Pharmacy
* Inventory
* Billing (Upcoming)
* Notification (Upcoming)

Goal: Clinical Cycle Complete

---

## PHASE 5

Enterprise Workflow

Services:

* Laboratory
* Radiology
* Insurance
* Reporting

Goal:

Hospital Grade HIS

---

## PHASE 6

Intelligence Layer

Services:

* Patient Timeline
* Smart Triage
* Clinical Decision Support
* AI Assistant

Goal:

Competitive Advantage

```

---

# 8. FRONTEND EXPERIENCE PRINCIPLES

## Design Language

Phong cách:

Enterprise Healthcare UI

Kết hợp:

- Ant Design Pro
- Glassmorphism nhẹ
- Medical Theme
- Dashboard First

---

## Layout

```text
┌─────────────────────────────┐
│ Header                      │
├─────┬───────────────────────┤
│Menu │ Main Content          │
│     │                       │
│     │                       │
└─────┴───────────────────────┘
```

---

## Dashboard Philosophy

Mỗi role có dashboard riêng.

Không dùng dashboard chung.

Ví dụ:

Doctor Dashboard

* Today's Patients
* Waiting Queue
* Pending Labs
* Pending Imaging

Reception Dashboard

* Check-In Queue
* Appointments Today
* New Patients

Admin Dashboard

* Revenue
* Visits
* Doctors
* System Health

---

# 9. SUCCESS CRITERIA

NovaCare được xem là hoàn chỉnh khi:

✓ Patient Registration

✓ Appointment

✓ Queue

✓ Consultation

✓ Diagnosis

✓ Prescription

✓ Billing

✓ Pharmacy

✓ Reporting

✓ AI Support

hoạt động đầy đủ theo workflow thực tế của bệnh viện.
