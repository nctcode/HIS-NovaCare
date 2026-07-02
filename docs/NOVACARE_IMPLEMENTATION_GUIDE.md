# NOVACARE IMPLEMENTATION GUIDE

## Phiên bản 1.0

### Hướng dẫn Triển khai Hệ thống Thông tin Bệnh viện Doanh nghiệp

---

# 1. TỔNG QUAN & HIỆN TRẠNG HỆ THỐNG

## 1.1 Mục đích

Tài liệu này cung cấp hướng dẫn chi tiết từng bước để phát triển và triển khai toàn bộ hệ thống NovaCare HIS theo đúng kiến trúc microservices đã thiết kế. Tài liệu được tổ chức theo từng giai đoạn (Phase), phản ánh đúng thứ tự ưu tiên và sự phụ thuộc giữa các module.

## 1.2 Hiện trạng hệ thống (Phase 1 đã hoàn thành)

| Thành phần                            | Trạng thái    | Cổng | Mô tả                                                                                      |
| --------------------------------------- | --------------- | ----- | -------------------------------------------------------------------------------------------- |
| **Discovery Service**             | ✅ Hoàn thành | 8761  | Netflix Eureka Server – đăng ký và phát hiện service                                  |
| **API Gateway**                   | ✅ Hoàn thành | 8080  | Spring Cloud Gateway – định tuyến, CORS, xác thực JWT                                  |
| **Identity Service**              | ✅ Hoàn thành | 8081  | Quản lý User, Role, StaffProfile, RBAC, JWT, phát sự kiện `UserRegisteredEvent`       |
| **Patient Service**               | ✅ Hoàn thành | 8082  | Quản lý Patient, Encounter, nhận sự kiện từ RabbitMQ để tạo hồ sơ bệnh nhân     |
| **AI Service**                    | ✅ Hoàn thành | 8000  | Python FastAPI + Gemini AI – hỗ trợ tư vấn y tế cơ bản                               |
| **RabbitMQ**                      | ✅ Hoàn thành | 5672  | Message Broker – trao đổi sự kiện bất đồng bộ                                       |
| **PostgreSQL**                    | ✅ Hoàn thành | 5432  | Database – 3 database logic:`his_identity_db`, `his_patient_db`, `his_appointment_db` |
| **Redis**                         | ✅ Hoàn thành | 6379  | Cache – lưu token blacklist và session                                                    |
| **Frontend (React + Ant Design)** | ✅ Hoàn thành | 5173  | Giao diện đăng nhập/đăng ký, dashboard phân quyền, quản lý nhân sự (Admin)      |

### 1.2.1 Các chức năng đã có sẵn

* Đăng nhập / đăng ký tài khoản (JWT)
* Phân quyền RBAC (Admin, Doctor, Patient, Nurse, Receptionist, Pharmacist, Accountant, Lab_Tech)
* Tạo tài khoản nhân sự y tế (Staff) – chỉ Admin
* Đăng ký bệnh nhân tại quầy (Receptionist)
* Tạo hồ sơ bệnh nhân tự động khi đăng ký online (qua RabbitMQ event)
* Quản lý lượt khám bệnh (Encounter) cơ bản
* Tích hợp AI Gemini hỗ trợ tư vấn

## 1.3 Công nghệ sử dụng

| Layer             | Công nghệ                | Version |
| ----------------- | -------------------------- | ------- |
| Backend Framework | Spring Boot                | 3.2.x   |
| Ngôn ngữ        | Java                       | 17      |
| Database          | PostgreSQL                 | 15+     |
| Message Queue     | RabbitMQ                   | 3.12.x  |
| Service Discovery | Netflix Eureka             | 4.x     |
| API Gateway       | Spring Cloud Gateway       | 4.x     |
| Frontend          | React + TypeScript         | 18+     |
| UI Library        | Ant Design                 | 5.x     |
| AI Service        | Python FastAPI + Gemini    | -       |
| Containerization  | Docker                     | 24.x    |
| CI/CD             | GitLab CI / GitHub Actions | -       |
| Monitoring        | Prometheus + Grafana       | -       |

## 1.4 Cấu trúc mã nguồn

**text**

```
NovaCare_v2/
├── backend/
│   ├── docker-compose.yml
│   ├── init.sql
│   ├── discovery-server/           # ✅ Hoàn thành
│   ├── api-gateway/                # ✅ Hoàn thành
│   ├── identity-service/           # ✅ Hoàn thành
│   ├── patient-service/            # ✅ Hoàn thành
│   ├── ai-service/                 # ✅ Hoàn thành
│   ├── master-data-service/        # ✅ Hoàn thành
│   ├── schedule-service/           # ✅ Hoàn thành
│   ├── appointment-service/        # ✅ Hoàn thành
│   ├── queue-service/              # ✅ Hoàn thành
│   ├── emr-service/                # ✅ Hoàn thành
│   ├── prescription-service/       # ✅ Hoàn thành
│   ├── pharmacy-service/           # ✅ Hoàn thành
│   ├── billing-service/            # ⬜ Phase 4
│   ├── notification-service/       # ⬜ Phase 4
│   ├── lab-service/                # ⬜ Phase 5
│   ├── ris-service/                # ⬜ Phase 5
│   ├── report-service/             # ⬜ Phase 5
│   └── insurance-service/          # ⬜ Phase 5
├── frontend/
│   ├── src/                        # ✅ Đã có cơ bản
│   │   ├── components/
│   │   ├── pages/
│   │   ├── context/
│   │   └── services/
│   └── package.json
└── docs/
    ├── NOVACARE_ENTERPRISE_BLUEPRINT.md
    ├── NOVACARE_DATABASE_DESIGN.md
    ├── NOVACARE_FRONTEND_DESIGN.md
    └── NOVACARE_IMPLEMENTATION_GUIDE.md (file này)
```

---

# 2. GIAI ĐOẠN 1: NỀN TẢNG (FOUNDATION) – ✅ ĐÃ HOÀN THÀNH

> **Mục tiêu** : Thiết lập các service cơ bản để hệ thống có thể khởi động và vận hành xác thực, quản lý người dùng, bệnh nhân.

## 2.1 Kiến trúc đã triển khai

```mermaid
graph TD
    User([Người dùng]) -->|HTTPS| GW[API Gateway :8080]
  
    GW -->|/api/v1/auth/**| ID[Identity Service :8081]
    GW -->|/api/v1/patients/**| PT[Patient Service :8082]
    GW -->|/api/v1/ai/**| AI[AI Service :8000]
    GW -->|/api/v1/admin/**| ID
  
    EUR[Discovery Server :8761] <-->|Register| GW
    EUR <-->|Register| ID
    EUR <-->|Register| PT
    EUR <-->|Register| AI
  
    ID -->|JDBC| DB[(PostgreSQL :5432)]
    PT -->|JDBC| DB
  
    ID -->|Publish UserRegisteredEvent| RMQ[RabbitMQ :5672]
    RMQ -->|Consume| PT
  
    ID <-->|Cache| RED[Redis :6379]
```

## 2.2 Các thành phần đã hoàn thiện

### 2.2.1 Discovery Service

* **Chức năng** : Đăng ký và phát hiện service.
* **Endpoint** : `http://localhost:8761/eureka`
* **Cấu hình** : `application.yaml` với `register-with-eureka: false`.

### 2.2.2 API Gateway

* **Chức năng** : Định tuyến request, áp dụng CORS, xác thực JWT qua filter.
* **Routes chính** :
* `/api/v1/auth/**` → Identity Service
* `/api/v1/admin/**` → Identity Service (yêu cầu ROLE_ADMIN)
* `/api/v1/patients/**` → Patient Service
* `/api/v1/ai/**` → AI Service
* **Filter** : `AuthenticationFilter` kiểm tra token và thêm header `X-User-Name`.

### 2.2.3 Identity Service

* **Entities** :
* `UserAccount` (UUID, username, email, password_hash, profileId, enabled, locked)
* `Role` (ADMIN, DOCTOR, PATIENT, NURSE, RECEPTIONIST, PHARMACIST, ACCOUNTANT, LAB_TECH)
* `StaffProfile` (fullName, practitionerLicense, department, roomId, phone, dateOfBirth, hireDate, active)
* **APIs** :
* `POST /api/v1/auth/register` – đăng ký tài khoản bệnh nhân (tự động gán ROLE_PATIENT, phát event `UserRegisteredEvent`)
* `POST /api/v1/auth/login` – trả về JWT
* `GET /api/v1/auth/me` – lấy thông tin user hiện tại
* `POST /api/v1/admin/staff/create` – Admin tạo tài khoản nhân sự y tế
* **Event** : `UserRegisteredEvent` (JSON) gửi đến exchange `novacare.patient.exchange` routing key `patient.user.registered`.

### 2.2.4 Patient Service

* **Entities** :
* `Patient` (patientCode, userAccountId, fullName, gender, dateOfBirth, phone, email, cccd, bhyt, bloodType, address, emergencyContact, status: PENDING_SETUP/ACTIVE/INACTIVE/DECEASED)
* `Encounter` (patient, doctorId, reasonForVisit, bloodPressure, heartRate, temperature, weight, diagnosis, icd10Code, notes, encounterTime)
* **APIs** :
* `GET /api/v1/patients` – danh sách bệnh nhân
* `GET /api/v1/patients/{id}` – chi tiết bệnh nhân
* `GET /api/v1/patients/search?query=...` – tìm kiếm
* `POST /api/v1/patients/register` – đăng ký tại quầy (kiểm tra trùng CCCD/BHYT, trả về 409 Conflict)
* `GET /api/v1/patients/{id}/records` – danh sách lượt khám
* `POST /api/v1/patients/{id}/records` – tạo lượt khám mới
* **Listener** : `PatientRegistrationListener` lắng nghe queue `patient-registration-queue`, tạo Patient với status `PENDING_SETUP` và sinh mã `BN-YYYY-XXXXX`.

### 2.2.5 Frontend

* **AuthContext** : Quản lý token, user, login/logout, kiểm tra role.
* **ProtectedRoute** : Chặn truy cập trái phép, hiển thị 403 Forbidden.
* **Sidebar** : Menu động theo role:
* Admin: Dashboard, Patients, Appointments, Admin Settings (User, Staff)
* Doctor: Dashboard, Patients, Appointments, EMR
* Patient: Dashboard, My Appointments, Medical Records
* **Trang Admin** : `StaffManagement` với form tạo nhân sự và danh sách staff.

---

# 3. GIAI ĐOẠN 2: LUỒNG TÁC NGHIỆP (OPERATIONAL WORKFLOW)

> **Mục tiêu** : Hoàn thiện luồng đặt lịch hẹn và hàng đợi khám bệnh.

 **Priority** : Cao – đây là luồng chính của bệnh nhân từ đăng ký đến khám.

## 3.1 Master Data Service (Dịch vụ dữ liệu danh mục)

### 3.1.1 Chức năng

Quản lý các danh mục dùng chung cho toàn hệ thống:

* Khoa/Phòng ban (Department)
* Phòng khám (Room)
* Chuyên khoa (Specialty)
* Mã bệnh ICD-10
* Danh mục dịch vụ y tế (Service Catalog)
* Danh mục thuốc (Medicine Catalog)

### 3.1.2 Database Design (tham khảo `NOVACARE_DATABASE_DESIGN.md`)

 **Database** : `his_master_db`

 **Bảng `departments`** :

**sql**

```
CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE,
    name VARCHAR(255),
    description TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0
);
```

 **Bảng `rooms`** :

**sql**

```
CREATE TABLE rooms (
    id BIGSERIAL PRIMARY KEY,
    room_code VARCHAR(50),
    room_name VARCHAR(255),
    department_id BIGINT,
    floor VARCHAR(20),
    active BOOLEAN DEFAULT TRUE,
    -- audit columns
);
```

 **Bảng `specialties`** :

**sql**

```
CREATE TABLE specialties (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50),
    name VARCHAR(255)
);
```

 **Bảng `icd10_codes`** :

**sql**

```
CREATE TABLE icd10_codes (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20),
    description TEXT
);
```

 **Bảng `service_catalogs`** :

**sql**

```
CREATE TABLE service_catalogs (
    id BIGSERIAL PRIMARY KEY,
    service_code VARCHAR(50),
    service_name VARCHAR(255),
    price NUMERIC(18,2),
    active BOOLEAN DEFAULT TRUE
);
```

### 3.1.3 Backend Implementation

 **Tạo project** : `master-data-service` (Spring Boot, port 8083)

 **Dependencies** :

**xml**

```
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
</dependencies>
```

 **`application.yaml`** :

**yaml**

```
spring:
  application:
    name: master-data-service
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:5432/his_master_db
    username: ${DB_USER:novacare}
    password: ${DB_PASSWORD:secure_password_123}
  jpa:
    hibernate:
      ddl-auto: validate

server:
  port: 8083

eureka:
  client:
    service-url:
      defaultZone: ${EUREKA_URL:http://localhost:8761/eureka}
```

 **Entity ví dụ – `Department`** :

**java**

```
@Entity
@Table(name = "departments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 50)
    private String code;

    @Column(length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean active = true;

    // Audit columns
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;
    private Long version = 0L;
}
```

 **Controller** :

**java**

```
@RestController
@RequestMapping("/api/v1/master/departments")
@RequiredArgsConstructor
public class DepartmentController {
    private final DepartmentService service;

    @GetMapping
    public ResponseEntity<List<Department>> getAll() {
        return ResponseEntity.ok(service.getAllActive());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Department> create(@Valid @RequestBody Department department) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(department));
    }

    // PUT, DELETE (admin only)
}
```

 **API Gateway route** : Thêm vào `application.yaml` của gateway:

**yaml**

```
- id: master-data-service
  uri: lb://MASTER-DATA-SERVICE
  predicates:
    - Path=/api/v1/master/**
```

### 3.1.4 Frontend – Quản lý danh mục

* **Router** : `/admin/master/departments`, `/admin/master/rooms`, `/admin/master/services`, `/admin/master/medicines`
* **Components** : Sử dụng `Table` và `Form` Ant Design để CRUD.
* **Role** : Chỉ Admin.

---

## 3.2 Schedule Service (Lịch làm việc của bác sĩ)

### 3.2.1 Chức năng

Quản lý lịch làm việc của bác sĩ theo ngày, ca khám, số lượng bệnh nhân tối đa, và nghỉ phép.

### 3.2.2 Database Design

 **Database** : `his_schedule_db`

 **Bảng `doctor_schedules`** :

**sql**

```
CREATE TABLE doctor_schedules (
    id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    room_id BIGINT,
    work_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    max_patients INTEGER DEFAULT 20,
    active BOOLEAN DEFAULT TRUE,
    -- audit columns
);
```

 **Bảng `doctor_leaves`** :

**sql**

```
CREATE TABLE doctor_leaves (
    id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    leave_date DATE NOT NULL,
    reason TEXT,
    -- audit columns
);
```

### 3.2.3 Backend Implementation

 **Tạo project** : `schedule-service` (port 8084)

 **Entities** :

* `DoctorSchedule`
* `DoctorLeave`

 **Repository** :

**java**

```
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
    List<DoctorSchedule> findByDoctorIdAndWorkDateBetween(Long doctorId, LocalDate start, LocalDate end);
    List<DoctorSchedule> findByWorkDate(LocalDate date);
}
```

 **Service logic** :

* Kiểm tra trùng lịch khi tạo schedule.
* Khi bác sĩ nghỉ, đánh dấu schedule đó là inactive.

 **API** :

* `GET /api/v1/schedule/doctors/{doctorId}?from=date&to=date` – lấy lịch của bác sĩ
* `POST /api/v1/schedule` – tạo lịch (Admin/Doctor tự)
* `POST /api/v1/schedule/leave` – đăng ký nghỉ

### 3.2.4 Frontend

* **Doctor Dashboard** : Hiển thị lịch tuần của bác sĩ (dạng lịch).
* **Admin** : Quản lý lịch cho toàn bộ bác sĩ.

---

## 3.3 Appointment Service (Đặt lịch hẹn)

### 3.3.1 Chức năng

Cho phép bệnh nhân đặt lịch hẹn với bác sĩ theo khung giờ trống. Quản lý trạng thái lịch hẹn (Scheduled, Confirmed, Completed, Cancelled, No-Show).

### 3.3.2 Database Design

 **Database** : `his_appointment_db` (đã được khởi tạo)

**Bảng `appointments`** (tham khảo database design):

**sql**

```
CREATE TABLE appointments (
    id BIGSERIAL PRIMARY KEY,
    appointment_code VARCHAR(50) UNIQUE,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    schedule_id BIGINT,
    appointment_date DATE NOT NULL,
    slot_time TIME NOT NULL,
    reason TEXT,
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    -- audit columns
);
```

 **Trạng thái** :

* `PENDING` – chờ xác nhận
* `CONFIRMED` – xác nhận
* `CHECKED_IN` – đã check-in
* `COMPLETED` – đã khám
* `CANCELLED` – hủy
* `NO_SHOW` – không đến

### 3.3.3 Backend Implementation

 **Tạo project** : `appointment-service` (port 8085)

 **Dependencies** : Spring Boot Web, JPA, Eureka Client, OpenFeign (để gọi sang Patient Service và Schedule Service)

 **Enable Feign** :

**java**

```
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class AppointmentApplication { ... }
```

 **Feign Client** :

**java**

```
@FeignClient(name = "PATIENT-SERVICE")
public interface PatientClient {
    @GetMapping("/api/v1/patients/{id}")
    PatientResponse getPatient(@PathVariable("id") Long id);
}
```

 **Service logic** :

1. Kiểm tra bệnh nhân tồn tại (gọi Patient Client)
2. Kiểm tra lịch của bác sĩ và khung giờ trống
3. Tạo appointment với status `PENDING`
4. (Optional) Gửi event `AppointmentCreatedEvent` để thông báo

 **API** :

* `POST /api/v1/appointments` – đặt lịch
* `GET /api/v1/appointments/patient/{patientId}` – lịch hẹn của bệnh nhân
* `GET /api/v1/appointments/doctor/{doctorId}?date=...` – lịch hẹn của bác sĩ
* `PUT /api/v1/appointments/{id}/status` – cập nhật trạng thái (Check-in, Complete, Cancel)

### 3.3.4 Frontend

* **Patient Portal** :
* Form đặt lịch: chọn bác sĩ → chọn ngày → chọn khung giờ trống → nhập lý do
* Danh sách lịch hẹn của tôi
* **Receptionist** :
* Quản lý lịch hẹn toàn bộ bệnh nhân
* Check-in cho bệnh nhân (cập nhật trạng thái)
* **Doctor Dashboard** :
* Xem lịch hẹn hôm nay

---

## 3.4 Queue Service (Quản lý hàng đợi khám bệnh)

### 3.4.1 Chức năng

Điều phối thứ tự khám bệnh dựa trên ưu tiên (cấp cứu > trẻ em/người già > bệnh nhân hẹn trước > bình thường). Hỗ trợ gọi số thứ tự qua WebSocket.

### 3.4.2 Database Design

 **Database** : `his_queue_db`

 **Bảng `queue_tickets`** :

**sql**

```
CREATE TABLE queue_tickets (
    id BIGSERIAL PRIMARY KEY,
    ticket_number VARCHAR(50) UNIQUE,
    appointment_id BIGINT,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    priority INTEGER DEFAULT 4,  -- 1=Emergency, 2=Elderly, 3=Pregnant, 4=Normal
    queue_status VARCHAR(50) DEFAULT 'WAITING', -- WAITING, CALLED, IN_PROGRESS, COMPLETED, SKIPPED
    called_time TIMESTAMP,
    completed_time TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

### 3.4.3 Backend Implementation

 **Tạo project** : `queue-service` (port 8086)

 **Service logic** :

1. Khi bệnh nhân check-in (từ Appointment), tạo `QueueTicket` với priority tính từ thông tin bệnh nhân:
   * Nếu bệnh nhân có ghi chú khẩn cấp → priority=1
   * Nếu tuổi > 80 hoặc < 6 → priority=2
   * Nếu bệnh nhân đã có appointment → priority=3
   * Còn lại → priority=4
2. Sắp xếp hàng đợi theo priority (tăng dần), sau đó theo thời gian tạo.
3. Hỗ trợ gọi bệnh nhân tiếp theo (Nurse/Receptionist).
4. Gửi sự kiện `QueueUpdatedEvent` qua WebSocket để cập nhật màn hình hiển thị.

 **API** :

* `POST /api/v1/queue/checkin` – tạo ticket (từ appointment)
* `GET /api/v1/queue/doctor/{doctorId}` – hàng đợi của bác sĩ
* `PUT /api/v1/queue/ticket/{id}/status` – cập nhật trạng thái (Call, Complete, Skip)
* `GET /api/v1/queue/current/{doctorId}` – số thứ tự đang được gọi

### 3.4.4 WebSocket Integration

 **Config** :

**java**

```
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws-queue").withSockJS();
    }
}
```

 **Controller** :

**java**

```
@Controller
public class QueueWebSocketController {
    @MessageMapping("/queue/update")
    @SendTo("/topic/queue/{doctorId}")
    public QueueUpdate sendQueueUpdate(@DestinationVariable Long doctorId, QueueUpdate update) {
        return update;
    }
}
```

### 3.4.5 Frontend

* **Receptionist/Nurse Dashboard** :
* Danh sách hàng đợi (có sắp xếp theo priority)
* Nút "Gọi tiếp" để gọi bệnh nhân
* Hiển thị số thứ tự đang gọi trên màn hình LCD (component riêng)
* **Patient** :
* Màn hình xem số thứ tự của mình (qua WebSocket)

---

## 3.5 Tích hợp giữa các service Phase 2

### Luồng đặt lịch → check-in → queue

```mermaid
sequenceDiagram
    participant Patient
    participant Frontend
    participant Gateway
    participant Appointment
    participant Queue
    participant Doctor
    participant WebSocket
  
    Patient->>Frontend: Đặt lịch hẹn
    Frontend->>Gateway: POST /appointments
    Gateway->>Appointment: Tạo Appointment (PENDING)
    Appointment-->>Frontend: Appointment ID
  
    Patient->>Frontend: Đến khám, check-in
    Frontend->>Gateway: PUT /appointments/{id}/status CHECKED_IN
    Gateway->>Appointment: Cập nhật trạng thái
    Appointment->>Queue: POST /queue/checkin (gửi appointmentId)
    Queue->>Queue: Tạo QueueTicket với priority
    Queue-->>WebSocket: Broadcast queue update
    WebSocket-->>Doctor: Cập nhật hàng đợi mới
    Queue-->>Frontend: Ticket number
    Frontend-->>Patient: Hiển thị số thứ tự
```

### RabbitMQ Events trong Phase 2

* `AppointmentCreatedEvent` → gửi đến Notification Service (để gửi email/SMS cho bệnh nhân) – sẽ triển khai ở Phase 4.
* `AppointmentCheckedInEvent` → gửi đến Queue Service để tạo ticket.

---

# 4. GIAI ĐOẠN 3: LUỒNG LÂM SÀNG (CLINICAL WORKFLOW)

> **Mục tiêu** : Hỗ trợ bác sĩ ghi nhận bệnh án, chẩn đoán, kê đơn và theo dõi điều trị.

## 4.1 EMR Service (Hồ sơ bệnh án điện tử)

### 4.1.1 Chức năng

* Quản lý Encounter (lượt khám) chi tiết: triệu chứng, tiền sử, dấu hiệu sinh tồn.
* Quản lý chẩn đoán (liên kết ICD-10).
* Quản lý ghi chú lâm sàng.
* Tích hợp với Lab Service và RIS Service để lấy kết quả cận lâm sàng.

### 4.1.2 Database Design

 **Database** : `his_emr_db`

**Bảng `encounters`** (mở rộng từ Patient Service):

**sql**

```
CREATE TABLE encounters (
    id BIGSERIAL PRIMARY KEY,
    encounter_number VARCHAR(50) UNIQUE,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    appointment_id BIGINT,
    encounter_date TIMESTAMP NOT NULL,
    chief_complaint TEXT,
    history_of_present_illness TEXT,
    past_medical_history TEXT,
    diagnosis_summary TEXT,
    status VARCHAR(50) DEFAULT 'IN_PROGRESS', -- IN_PROGRESS, COMPLETED, CANCELLED
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

 **Bảng `vital_signs`** :

**sql**

```
CREATE TABLE vital_signs (
    id BIGSERIAL PRIMARY KEY,
    encounter_id BIGINT NOT NULL,
    height_cm NUMERIC(5,2),
    weight_kg NUMERIC(5,2),
    bmi NUMERIC(5,2),
    temperature NUMERIC(4,2),
    pulse INTEGER,
    respiratory_rate INTEGER,
    systolic_bp INTEGER,
    diastolic_bp INTEGER,
    taken_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

 **Bảng `diagnoses`** :

**sql**

```
CREATE TABLE diagnoses (
    id BIGSERIAL PRIMARY KEY,
    encounter_id BIGINT NOT NULL,
    icd10_code VARCHAR(20) NOT NULL,
    diagnosis_name VARCHAR(255) NOT NULL,
    is_primary BOOLEAN DEFAULT FALSE,
    notes TEXT
);
```

 **Bảng `clinical_notes`** :

**sql**

```
CREATE TABLE clinical_notes (
    id BIGSERIAL PRIMARY KEY,
    encounter_id BIGINT NOT NULL,
    note_type VARCHAR(50), -- SOAP, PROGRESS, DISCHARGE
    content TEXT,
    created_at TIMESTAMP
);
```

### 4.1.3 Backend Implementation

 **Tạo project** : `emr-service` (port 8087)

 **Feign Clients** :

* `PatientClient` – lấy thông tin bệnh nhân
* `DoctorClient` (từ Identity Service) – lấy thông tin bác sĩ

 **Service logic** :

1. Khi bắt đầu khám (từ Appointment) → tạo Encounter với status `IN_PROGRESS`.
2. Bác sĩ nhập dấu hiệu sinh tồn, chẩn đoán, ghi chú.
3. Có thể chỉ định xét nghiệm/hình ảnh (gửi event sang Lab/RIS).
4. Kết thúc khám → cập nhật status `COMPLETED`.

 **API** :

* `POST /api/v1/emr/encounters` – bắt đầu lượt khám
* `PUT /api/v1/emr/encounters/{id}` – cập nhật
* `POST /api/v1/emr/encounters/{id}/vitals` – thêm dấu hiệu sinh tồn
* `POST /api/v1/emr/encounters/{id}/diagnoses` – thêm chẩn đoán
* `POST /api/v1/emr/encounters/{id}/notes` – thêm ghi chú
* `GET /api/v1/emr/patients/{patientId}/history` – xem lịch sử khám bệnh

 **RabbitMQ Events** :

* `EncounterCreatedEvent` → thông báo để Billing Service chuẩn bị hóa đơn.
* `LabOrderCreatedEvent` → gửi đến Lab Service.
* `ImagingOrderCreatedEvent` → gửi đến RIS Service.

### 4.1.4 Frontend – Doctor Portal

 **Màn hình khám bệnh** :

**text**

```
┌────────────────────────────────────────────────────────────────────┐
│ 📋 Bệnh án - Nguyễn Văn A (BN-2024-001)                         │
│ [Lưu] [Hoàn thành] [In] [Gửi xét nghiệm] [Gửi CĐHA]             │
├────────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────┐ ┌────────────────────────────────────┐ │
│ │ Thông tin bệnh nhân   │ │ Dấu hiệu sinh tồn                 │ │
│ │ Họ tên: Nguyễn Văn A  │ │  🩺 Huyết áp: 120/80             │ │
│ │ Giới tính: Nam        │ │  ❤️ Nhịp tim: 72                  │ │
│ │ Ngày sinh: 15/01/1985 │ │  🌡️ Nhiệt độ: 37.2               │ │
│ │ BHYT: 1234567890      │ │  📏 Chiều cao: 170                │ │
│ └──────────────────────┘ │  ⚖️ Cân nặng: 65                  │ │
│                          └────────────────────────────────────┘ │
│ ┌────────────────────────────────────────────────────────────────┐│
│ │ Lý do khám: [________________________________________]        ││
│ │ Tiền sử: [________________________________________]          ││
│ └────────────────────────────────────────────────────────────────┘│
│ ┌────────────────────────────────────────────────────────────────┐│
│ │ Chẩn đoán                                                    ││
│ │ Mã ICD-10: [J01 ▼]  Tên: [Viêm xoang cấp]  ☑ Chẩn đoán chính││
│ │ [Thêm chẩn đoán]                                             ││
│ └────────────────────────────────────────────────────────────────┘│
│ ┌──────────────────────────┐ ┌──────────────────────────────┐   │
│ │ Đơn thuốc                │ │ Yêu cầu cận lâm sàng         │   │
│ │ [+ Thêm thuốc]           │ │ [+ Xét nghiệm] [+ Chụp chiếu] │   │
│ │ 1. Paracetamol 500mg    │ │ - XN máu                     │   │
│ │    uống 2 lần/ngày x 5 ngày│ │ - X-quang ngực              │   │
│ └──────────────────────────┘ └──────────────────────────────┘   │
└────────────────────────────────────────────────────────────────────┘
```

---

# 5. GIAI ĐOẠN 4: ĐIỀU TRỊ & TÀI CHÍNH (TREATMENT & FINANCIAL)

> **Mục tiêu** : Hoàn chỉnh chu trình khám chữa bệnh với cấp phát thuốc, thanh toán viện phí, và thông báo.

## 5.1 Pharmacy Service (Dược)

### 5.1.1 Chức năng

* Quản lý danh mục thuốc.
* Quản lý tồn kho, lô hàng (batch).
* Nhận đơn thuốc từ EMR và thực hiện cấp phát.
* Cập nhật số lượng tồn kho khi cấp phát.

### 5.1.2 Database Design

 **Database** : `his_pharmacy_db`

 **Bảng `medicines`** :

**sql**

```
CREATE TABLE medicines (
    id BIGSERIAL PRIMARY KEY,
    medicine_code VARCHAR(50) UNIQUE,
    medicine_name VARCHAR(255) NOT NULL,
    generic_name VARCHAR(255),
    unit VARCHAR(50),
    price NUMERIC(18,2),
    active BOOLEAN DEFAULT TRUE
);
```

 **Bảng `inventory_batches`** :

**sql**

```
CREATE TABLE inventory_batches (
    id BIGSERIAL PRIMARY KEY,
    medicine_id BIGINT NOT NULL,
    batch_no VARCHAR(100) NOT NULL,
    quantity INTEGER NOT NULL,
    manufacture_date DATE,
    expiry_date DATE NOT NULL,
    created_at TIMESTAMP
);
```

**Bảng `prescriptions`** (liên kết với EMR):

**sql**

```
CREATE TABLE prescriptions (
    id BIGSERIAL PRIMARY KEY,
    prescription_no VARCHAR(50) UNIQUE,
    encounter_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, DISPENSED, CANCELLED
    issued_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

 **Bảng `prescription_items`** :

**sql**

```
CREATE TABLE prescription_items (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    medicine_id BIGINT NOT NULL,
    dosage VARCHAR(100),
    frequency VARCHAR(100),
    duration_days INTEGER,
    quantity INTEGER,
    instructions TEXT
);
```

 **Bảng `dispense_records`** :

**sql**

```
CREATE TABLE dispense_records (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    pharmacist_id BIGINT NOT NULL,
    dispense_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.1.3 Backend Implementation

 **Tạo project** : `pharmacy-service` (port 8089)

 **API** :

* `GET /api/v1/pharmacy/medicines` – danh sách thuốc và số lượng tồn kho tổng hợp
* `POST /api/v1/pharmacy/dispense` – xuất kho và cấp phát đơn thuốc
* `GET /api/v1/pharmacy/dispense/prescription/{prescriptionId}` – lịch sử cấp phát theo đơn thuốc
* `GET /api/v1/pharmacy/inventory/medicine/{medicineId}` – danh sách các lô thuốc khả dụng (FEFO)
* `GET /api/v1/pharmacy/inventory/low-stock` – danh sách các loại thuốc cảnh báo tồn kho thấp
* `GET /api/v1/pharmacy/inventory/expiring` – danh sách các lô thuốc cận hạn sử dụng
* `POST /api/v1/pharmacy/inventory/receive` – khai báo nhập kho lô thuốc mới

 **Logic cấp phát** :

1. Kiểm tra số lượng tồn kho trong các lô hàng còn hạn sử dụng (sắp xếp tăng dần theo `expiry_date` – nguyên tắc FEFO).
2. Trừ số lượng tồn kho `remaining_quantity` của các lô hàng tương ứng và lưu trữ bản ghi cấp phát `dispense_items`.
3. Ghi nhận nhật ký giao dịch kho `inventory_transactions` với kiểu `DISPENSED`.
4. Gọi `prescription-service` cập nhật trạng thái đơn thuốc thành `DISPENSED`.
5. Phát sự kiện `PrescriptionDispensedEvent` tới `billing.exchange` để thông báo xuất hóa đơn viện phí.

### 5.1.4 Frontend – Pharmacist Dashboard

* Danh sách đơn thuốc chờ cấp phát
* Chi tiết đơn: thông tin bệnh nhân, thuốc, liều lượng
* Nút "Cấp phát" xác nhận và trừ kho

---

## 5.2 Billing Service (Hóa đơn & thanh toán)

### 5.2.1 Chức năng

* Tạo hóa đơn tự động dựa trên Encounter (phí khám, xét nghiệm, chụp chiếu, thuốc).
* Tính toán bảo hiểm (đồng chi trả).
* Quản lý thanh toán, tạm ứng, quyết toán.

### 5.2.2 Database Design

 **Database** : `his_billing_db`

 **Bảng `invoices`** :

**sql**

```
CREATE TABLE invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_no VARCHAR(50) UNIQUE,
    patient_id BIGINT NOT NULL,
    encounter_id BIGINT,
    total_amount NUMERIC(18,2) DEFAULT 0,
    insurance_amount NUMERIC(18,2) DEFAULT 0,
    discount_amount NUMERIC(18,2) DEFAULT 0,
    payable_amount NUMERIC(18,2) DEFAULT 0,
    paid_amount NUMERIC(18,2) DEFAULT 0,
    status VARCHAR(50) DEFAULT 'PENDING', -- PENDING, PARTIAL, PAID, CANCELLED
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
```

 **Bảng `invoice_items`** :

**sql**

```
CREATE TABLE invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    service_code VARCHAR(50),
    service_name VARCHAR(255),
    quantity INTEGER DEFAULT 1,
    unit_price NUMERIC(18,2),
    amount NUMERIC(18,2)
);
```

 **Bảng `payments`** :

**sql**

```
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL,
    payment_method VARCHAR(50), -- CASH, CARD, INSURANCE, TRANSFER
    amount NUMERIC(18,2),
    paid_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reference_no VARCHAR(100)
);
```

### 5.2.3 Backend Implementation

 **Tạo project** : `billing-service` (port 8089)

 **RabbitMQ Listeners** :

* Lắng nghe `EncounterCreatedEvent` → tạo hóa đơn sơ bộ.
* Lắng nghe `PrescriptionDispensedEvent` → thêm phí thuốc vào hóa đơn.
* Lắng nghe `LabResultReadyEvent` → thêm phí xét nghiệm.

 **API** :

* `GET /api/v1/billing/invoices/patient/{patientId}` – hóa đơn của bệnh nhân
* `GET /api/v1/billing/invoices/{id}` – chi tiết hóa đơn
* `POST /api/v1/billing/invoices/{id}/payment` – thanh toán
* `GET /api/v1/billing/invoices/{id}/insurance` – tính toán bảo hiểm

 **Logic thanh toán** :

1. Tính tổng tiền dựa trên services + thuốc.
2. Áp dụng bảo hiểm (gọi Insurance Service nếu có).
3. Trừ đi số tiền đã tạm ứng (nếu có).
4. Cập nhật `paid_amount` và `status`.

### 5.2.4 Frontend – Accountant Dashboard

* Danh sách hóa đơn chờ thanh toán
* Chi tiết hóa đơn với danh sách dịch vụ
* Form thanh toán: chọn phương thức, nhập số tiền, in hóa đơn

---

## 5.3 Notification Service (Thông báo)

### 5.3.1 Chức năng

Gửi thông báo qua email, SMS (hoặc trong app) cho bệnh nhân và nhân viên y tế.

* Xác nhận lịch hẹn
* Nhắc hẹn trước 1 ngày
* Thông báo kết quả xét nghiệm
* Thông báo hóa đơn

### 5.3.2 Backend Implementation

 **Tạo project** : `notification-service` (port 8090)

 **RabbitMQ Listeners** :

* `AppointmentCreatedEvent` → gửi email/SMS xác nhận
* `AppointmentReminderEvent` → gửi nhắc hẹn
* `LabResultReadyEvent` → thông báo kết quả
* `InvoiceCreatedEvent` → thông báo hóa đơn

 **Service** :

**java**

```
@Service
public class EmailService {
    public void sendEmail(String to, String subject, String body) {
        // tích hợp JavaMailSender hoặc SendGrid
    }
}

@Service
public class SmsService {
    public void sendSms(String phone, String message) {
        // tích hợp Twilio hoặc API nhà mạng
    }
}
```

---

# 6. GIAI ĐOẠN 5: MỞ RỘNG DOANH NGHIỆP (ENTERPRISE WORKFLOW)

> **Mục tiêu** : Tích hợp các phân hệ xét nghiệm, chẩn đoán hình ảnh, bảo hiểm, và báo cáo để đạt chuẩn bệnh viện đa khoa.

## 6.1 Laboratory Service (LIS – Laboratory Information System)

### 6.1.1 Chức năng

* Nhận yêu cầu xét nghiệm từ EMR.
* Quản lý mẫu bệnh phẩm (barcode).
* Nhập kết quả xét nghiệm (thủ công hoặc từ máy tích hợp).
* Phê duyệt kết quả và trả về EMR.

### 6.1.2 Database Design

 **Database** : `his_lab_db`

 **Bảng `lab_orders`** :

**sql**

```
CREATE TABLE lab_orders (
    id BIGSERIAL PRIMARY KEY,
    order_code VARCHAR(50) UNIQUE,
    encounter_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    test_name VARCHAR(255),
    sample_type VARCHAR(50),
    status VARCHAR(50) DEFAULT 'ORDERED', -- ORDERED, COLLECTED, IN_PROGRESS, COMPLETED, CANCELLED
    ordered_at TIMESTAMP,
    collected_at TIMESTAMP,
    completed_at TIMESTAMP
);
```

 **Bảng `lab_results`** :

**sql**

```
CREATE TABLE lab_results (
    id BIGSERIAL PRIMARY KEY,
    lab_order_id BIGINT NOT NULL,
    test_code VARCHAR(50),
    test_name VARCHAR(255),
    value VARCHAR(100),
    unit VARCHAR(50),
    reference_range VARCHAR(100),
    is_abnormal BOOLEAN DEFAULT FALSE,
    validated_by BIGINT,
    validated_at TIMESTAMP
);
```

### 6.1.3 Backend Implementation

* API tạo yêu cầu xét nghiệm (từ EMR)
* API cập nhật kết quả (Lab Tech)
* API phê duyệt kết quả (Lab Supervisor)
* Gửi event `LabResultReadyEvent` khi hoàn thành

---

## 6.2 Radiology Service (RIS – Radiology Information System)

### 6.2.1 Chức năng

* Nhận yêu cầu chụp chiếu từ EMR.
* Quản lý lịch chụp (schedule).
* Lưu trữ và truy xuất hình ảnh DICOM (tích hợp PACS).
* Bác sĩ CĐHA đọc phim và trả kết quả.

### 6.2.2 Database Design

 **Database** : `his_ris_db`

 **Bảng `imaging_orders`** :

**sql**

```
CREATE TABLE imaging_orders (
    id BIGSERIAL PRIMARY KEY,
    order_code VARCHAR(50) UNIQUE,
    encounter_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    modality VARCHAR(50), -- XRAY, CT, MRI, US
    body_part VARCHAR(100),
    status VARCHAR(50) DEFAULT 'ORDERED',
    ordered_at TIMESTAMP,
    scheduled_at TIMESTAMP,
    completed_at TIMESTAMP
);
```

 **Bảng `imaging_results`** :

**sql**

```
CREATE TABLE imaging_results (
    id BIGSERIAL PRIMARY KEY,
    imaging_order_id BIGINT NOT NULL,
    result_text TEXT, -- kết luận của bác sĩ CĐHA
    dicom_uid VARCHAR(255), -- tham chiếu đến PACS
    validated_by BIGINT,
    validated_at TIMESTAMP
);
```

### 6.2.3 Frontend – DICOM Viewer (tích hợp)

Sử dụng thư viện `dicomweb` hoặc `OHIF Viewer` để xem hình ảnh trực tiếp trong trình duyệt.

---

## 6.3 Insurance Service (Bảo hiểm y tế)

### 6.3.1 Chức năng

* Quản lý thẻ bảo hiểm của bệnh nhân.
* Tính toán quyền lợi bảo hiểm (đồng chi trả).
* Tạo file XML gửi lên cổng BHYT quốc gia.

### 6.3.2 Database Design

 **Database** : `his_insurance_db`

 **Bảng `insurance_policies`** :

**sql**

```
CREATE TABLE insurance_policies (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    policy_number VARCHAR(50) UNIQUE,
    provider VARCHAR(255),
    coverage_type VARCHAR(50),
    valid_from DATE,
    valid_to DATE,
    copay_percent INTEGER DEFAULT 20, -- % bệnh nhân tự chi trả
    active BOOLEAN DEFAULT TRUE
);
```

### 6.3.3 Logic tính toán

* Khi thanh toán, gọi Insurance Service để lấy thông tin `copay_percent`.
* Số tiền bảo hiểm chi trả = `total_amount * (100 - copay_percent) / 100`.

---

## 6.4 Report Service (Báo cáo & Thống kê)

### 6.4.1 Chức năng

Tạo báo cáo quản trị:

* Báo cáo doanh thu theo khoa, theo tháng
* Báo cáo số lượng bệnh nhân, lượt khám
* Báo cáo tồn kho thuốc
* Báo cáo KPI bác sĩ
* Xuất Excel/PDF

### 6.4.2 Backend

* Sử dụng `JasperReports` hoặc `Apache POI` để xuất file.
* Lấy dữ liệu từ nhiều database (qua Feign Client).
* Cache kết quả để tối ưu hiệu suất.

---

# 7. GIAI ĐOẠN 6: TRÍ TUỆ NHÂN TẠO (INTELLIGENCE LAYER)

> **Mục tiêu** : Tạo lợi thế cạnh tranh bằng AI hỗ trợ ra quyết định lâm sàng và tối ưu hóa vận hành.

## 7.1 Patient Timeline Service

* Tự động tổng hợp lịch sử y tế của bệnh nhân từ các nguồn (EMR, Lab, RIS, Pharmacy).
* Hiển thị dạng timeline trực quan.

## 7.2 Smart Triage Service

* Dựa trên triệu chứng và dấu hiệu sinh tồn, đề xuất mức độ ưu tiên cấp cứu (triage score).
* Tích hợp vào Queue Service để tự động sắp xếp.

## 7.3 Clinical Decision Support System (CDSS)

* Cảnh báo tương tác thuốc khi bác sĩ kê đơn.
* Đề xuất chẩn đoán dựa trên triệu chứng (sử dụng AI).
* Gợi ý xét nghiệm/phác đồ điều trị.

## 7.4 AI Assistant (Nâng cao)

* Tích hợp sâu với Gemini để hỗ trợ bác sĩ tóm tắt bệnh án, gợi ý câu hỏi, và dịch thuật ngữ y khoa.
* Có thể mở rộng thêm các model khác như GPT-4 hoặc các model chuyên biệt y khoa của Việt Nam.

---

# 8. KIỂM THỬ TÍCH HỢP (TESTING)

## 8.1 Unit Tests (JUnit + Mockito)

 **Ví dụ** : Test Identity Service – đăng ký user

**java**

```
@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testRegisterSuccess() throws Exception {
        String request = "{\"username\":\"testuser\",\"email\":\"test@email.com\",\"password\":\"pass123\"}";
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"));
    }
}
```

## 8.2 Integration Tests (Testcontainers)

Sử dụng Testcontainers để chạy PostgreSQL, RabbitMQ, Redis trong môi trường test.

## 8.3 End-to-End Tests (Cypress/Playwright)

 **Scenario** : Bệnh nhân đặt lịch hẹn thành công

1. Đăng nhập với vai trò Patient.
2. Điền form đặt lịch: chọn bác sĩ, ngày, giờ.
3. Xác nhận lịch hẹn xuất hiện trong danh sách "Lịch hẹn của tôi".
4. Đăng xuất, đăng nhập với vai trò Receptionist.
5. Kiểm tra danh sách lịch hẹn chờ xác nhận.
6. Thực hiện check-in và kiểm tra hàng đợi xuất hiện đúng.

## 8.4 Performance Tests (JMeter)

* Mô phỏng 1000 bệnh nhân đặt lịch hẹn đồng thời.
* Đo thời gian phản hồi API, throughput.
* Kiểm tra khả năng scale của RabbitMQ và PostgreSQL.

---

# 9. TRIỂN KHAI PRODUCTION

## 9.1 Docker Compose cho Production

**yaml**

```
version: '3.8'
services:
  postgres:
    image: postgres:15
    environment:
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    deploy:
      resources:
        limits:
          memory: 2G

  rabbitmq:
    image: rabbitmq:3.12-management
    environment:
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USER}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASS}
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq

  discovery-server:
    build: ./discovery-server
    ports:
      - "8761:8761"

  api-gateway:
    build: ./api-gateway
    ports:
      - "80:8080"
    depends_on:
      - discovery-server
      - identity-service
      - patient-service

  # ... các service khác
```

## 9.2 Kubernetes (Helm Charts)

Sử dụng Helm để quản lý deployment trên Kubernetes cluster.

 **Values.yaml** :

**yaml**

```
replicaCount: 2
image:
  repository: novacare/identity-service
  tag: latest
  pullPolicy: Always

service:
  type: ClusterIP
  port: 8081

resources:
  limits:
    cpu: 1000m
    memory: 1Gi
  requests:
    cpu: 500m
    memory: 512Mi

env:
  DB_HOST: postgres-service
  RABBITMQ_HOST: rabbitmq-service
  EUREKA_URL: http://discovery-service:8761/eureka
```

## 9.3 CI/CD Pipeline (GitLab CI)

**yaml**

```
stages:
  - build
  - test
  - deploy

build:
  stage: build
  script:
    - mvn clean package
    - docker build -t novacare/$CI_PROJECT_NAME:$CI_COMMIT_SHA .
    - docker push novacare/$CI_PROJECT_NAME:$CI_COMMIT_SHA

test:
  stage: test
  script:
    - mvn test

deploy:
  stage: deploy
  script:
    - kubectl set image deployment/$CI_PROJECT_NAME $CI_PROJECT_NAME=novacare/$CI_PROJECT_NAME:$CI_COMMIT_SHA
    - kubectl rollout status deployment/$CI_PROJECT_NAME
  only:
    - main
```

## 9.4 Monitoring & Alerting

* **Prometheus** : Thu thập metrics từ Spring Boot Actuator.
* **Grafana** : Dashboard hiển thị health, CPU, memory, response time.
* **Alertmanager** : Gửi cảnh báo qua Slack/Email khi service down hoặc lỗi cao.

---

# 10. KẾT LUẬN VÀ LỘ TRÌNH

| Giai đoạn | Module                                           | Trạng thái          | Dự kiến hoàn thành |
| ----------- | ------------------------------------------------ | --------------------- | ---------------------- |
| Phase 1     | Foundation                                       | ✅ Hoàn thành       | -                      |
| Phase 2     | Master Data, Schedule, Appointment, Queue        | ✅ Hoàn thành       | -                      |
| Phase 3     | EMR (Encounter, Diagnosis, Vitals, Prescription) | ✅ Hoàn thành       | -                      |
| Phase 4     | Pharmacy, Billing, Notification                  | ⏳ Đang phát triển (Đã xong Pharmacy) | 2 tuần |
| Phase 5     | Lab, RIS, Insurance, Reporting                   | ⬜ Kế hoạch         | 4 tuần                |
| Phase 6     | AI, CDSS, Patient Timeline                       | ⬜ Kế hoạch         | 4 tuần                |

 **Tổng thời gian ước tính hoàn thành toàn bộ các Phase 2–6** : ~ 4 – 6 tháng (tùy quy mô team).

---

*Tài liệu này là một phần của bộ tài liệu thiết kế NovaCare HIS v1.0 – Cập nhật theo hiện trạng hệ thống ngày 19/06/2026.*

This response is AI-generated, for reference only.
