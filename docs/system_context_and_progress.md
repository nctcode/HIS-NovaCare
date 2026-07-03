# BẢN THIẾT KẾ KIẾN TRÚC DOANH NGHIỆP & TÀI LIỆU KHÔI PHỤC NGỮ CẢNH HỆ THỐNG NOVACARE HIS

> **Tài liệu bàn giao tối quan trọng** dành cho Enterprise Solution Architect, CTO, Chief Architect, và AI Coding Assistant ở các phiên làm việc tiếp theo. Tài liệu này cung cấp cái nhìn toàn diện từ bức tranh kiến trúc vĩ mô của hệ thống Quản lý Bệnh viện (HIS) cấp doanh nghiệp, cho tới chi tiết mã nguồn, cấu hình hạ tầng hiện hữu và lộ trình triển khai chi tiết.

---

## PHẦN 1: BẢN THIẾT KẾ KIẾN TRÚC TỔNG THỂ DOANH NGHIỆP (ENTERPRISE HIS BLUEPRINT)

NovaCare HIS được thiết kế dựa trên các tiêu chuẩn công nghệ và nghiệp vụ y tế hiện đại nhằm đáp ứng tải cao, hoạt động 24/7 của các bệnh viện đa khoa quy mô lớn (từ 500 - 2000 giường bệnh). Hệ thống ưu tiên sự liền mạch, chính xác của quy trình lâm sàng và phi lâm sàng trước khi tích hợp các tính năng AI hỗ trợ quyết định y khoa.

### 1. Kiến Trúc Hạ Tầng & Triển Khai (Infrastructure Topology)

```mermaid
graph TD
    User([Người dùng / Nhân viên / Bệnh nhân]) -->|HTTPS / WSS| GW[api-gateway: 8080]
    
    subgraph Core Orchestration
        GW -->|Route & CORS| ID_S[identity-service: 8081]
        GW -->|Route| PT_S[patient-service: 8082]
        GW -->|Route| AI_S[ai-service: 8000]
        GW -->|Route| BL_S[billing-service: 8090]
        GW -->|Route| NF_S[notification-service: 8091]
        GW -->|Route| LB_S[lab-service: 8092]
        
        EUR[discovery-server: 8761] <-->|Register & Discover| GW
        EUR <-->|Register & Discover| ID_S
        EUR <-->|Register & Discover| PT_S
        EUR <-->|Register & Discover| AI_S
        EUR <-->|Register & Discover| BL_S
        EUR <-->|Register & Discover| NF_S
        EUR <-->|Register & Discover| LB_S
    end

    subgraph Data & Messaging Layer
        ID_S -->|JDBC| DB[(PostgreSQL: 5432)]
        PT_S -->|JDBC| DB
        BL_S -->|JDBC| DB
        NF_S -->|JDBC| DB
        LB_S -->|JDBC| DB
        
        ID_S -->|Publish UserRegisteredEvent| RMQ{RabbitMQ Broker: 5672}
        LB_S -->|Publish LabResultReadyEvent| RMQ
        RMQ -->|Consume Event| PT_S
        RMQ -->|Consume Event| BL_S
        RMQ -->|Consume Event| NF_S
        
        ID_S <-->|Session Cache & Token Blacklist| RED[(Redis Cache: 6379)]
        PT_S <-->|Metadata & Query Cache| RED
    end

    subgraph External Integrations
        AI_S -->|Generative Text AI| GEM[Gemini API v1.5 Pro]
    end
    
    classDef service fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef database fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px;
    classDef broker fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    
    class GW,ID_S,PT_S,AI_S,BL_S,NF_S,LB_S,EUR service;
    class DB,RED database;
    class RMQ broker;
```

*   **API Gateway**: Đóng vai trò là điểm truy cập duy nhất (Single Point of Entry) bảo vệ hệ thống bên trong, chịu trách nhiệm định tuyến request, xử lý CORS, phân tải và tích hợp rate limiting chống DDoS.
*   **Service Discovery (Eureka Server)**: Quản lý đăng ký động và kiểm tra sức khỏe (Health Check) của các service, cho phép hệ thống mở rộng quy mô (Auto-scaling) mà không cần cấu hình lại IP thủ công.
*   **Database per Service Pattern**: Mỗi service sở hữu database logic riêng chạy trên hệ quản trị cơ sở dữ liệu PostgreSQL để đảm bảo tính độc lập dữ liệu, tránh tình trạng nghẽn cổ chai (Database Bottleneck).
*   **Asynchronous Choreography Messaging**: Sử dụng RabbitMQ làm xương sống trung chuyển các sự kiện nghiệp vụ bất đồng bộ (ví dụ: tạo hồ sơ bệnh nhân rỗng khi có tài khoản mới), giúp hệ thống có tính lỏng cực tốt (Loose Coupling) và chống nghẽn khi tải cao.

---

### 2. Thiết Kế Các Phân Hệ Nghiệp Vụ Bệnh Viện Thực Tế (Hospital Core Modules)

Một hệ thống HIS cấp doanh nghiệp hoạt động thực tế tại bệnh viện bắt buộc phải tích hợp đầy đủ các luồng nghiệp vụ sau:

#### A. Phân Hệ Đón Tiếp & Xếp Hàng Khám (Queue Management System - QMS)
*   **Nhiệm vụ**: Điều phối luồng người bệnh từ lúc bước vào bệnh viện đến các phòng khám chuyên khoa, xét nghiệm, chẩn đoán hình ảnh và quầy thuốc.
*   **Giải pháp nghiệp vụ**: 
    *   Bệnh nhân đăng ký qua kiosk tự động hoặc quầy tiếp đón được cấp số thứ tự khám (STT).
    *   Thuật toán QMS tự động tính điểm ưu tiên dựa trên: Đối tượng ưu tiên (Cấp cứu > Trẻ em dưới 6 tuổi/Người già trên 80 tuổi > Bệnh nhân đặt lịch hẹn trước > Bệnh nhân khám thông thường).
    *   Tại mỗi phòng khám, màn hình LCD hiển thị số thứ tự đang khám và số tiếp theo. Hệ thống hỗ trợ gọi loa tự động thông qua Text-to-Speech.
    *   Trạng thái hàng đợi chuyển động thời gian thực (Real-time) qua WebSocket từ backend.

#### B. Phân Hệ Khám Bệnh Ngoại Trú (Outpatient Module - EMR)
*   **Nhiệm vụ**: Hỗ trợ bác sĩ tại các phòng khám chuyên khoa thực hiện chẩn đoán lâm sàng và ra quyết định điều trị.
*   **Giải pháp nghiệp vụ**:
    *   Bác sĩ tiếp nhận bệnh nhân theo hàng đợi QMS.
    *   **Bệnh án ngoại trú**: Ghi nhận triệu chứng cơ năng, tiền sử bệnh, chỉ số sinh tồn (huyết áp, nhịp tim, nhiệt độ, cân nặng).
    *   **Chỉ định cận lâm sàng (CLS)**: Bác sĩ chọn các dịch vụ xét nghiệm (máu, nước tiểu) hoặc chẩn đoán hình ảnh (siêu âm, X-quang) trực tiếp trên giao diện. Thông tin chỉ định được gửi ngay lập tức sang phân hệ LIS/RIS thông qua Event-driven.
    *   **Chẩn đoán ICD-10**: Tích hợp danh mục mã bệnh ICD-10 tiêu chuẩn quốc tế và Bộ Y Tế Việt Nam, hỗ trợ tìm kiếm nhanh theo mã hoặc tên bệnh.
    *   **Kê đơn thuốc điện tử**: Kê đơn thuốc điều trị ngoại trú liên kết trực tiếp với danh mục dược của nhà thuốc bệnh viện, kiểm tra tự động cảnh báo tương tác thuốc và liều lượng tối đa.

#### C. Phân Hệ Quản Lý Bệnh Án Nội Trú (Inpatient & Clinical Module)
*   **Nhiệm vụ**: Quản lý toàn bộ vòng đời điều trị nội trú của bệnh nhân tại các khoa phòng (từ lúc nhập viện, chuyển khoa, điều trị hàng ngày đến lúc xuất viện).
*   **Giải pháp nghiệp vụ**:
    *   **Quản lý Bệnh phòng & Giường bệnh**: Sơ đồ hóa trực quan trạng thái giường bệnh (giường trống, giường có bệnh nhân, giường chờ vệ sinh) để điều dưỡng khoa tiếp nhận bệnh nhân nhanh chóng.
    *   **Tờ điều trị hàng ngày (Treatment Sheet)**: Bác sĩ ra y lệnh điều trị mỗi ngày gồm: thuốc tiêm/uống, chế độ chăm sóc của điều dưỡng, chế độ dinh dưỡng, chỉ định CLS theo dõi.
    *   **Hồ sơ Bệnh án điện tử (EMR)**: Tổng hợp tất cả thông tin hành chính, quá trình điều trị, kết quả xét nghiệm, kết quả chẩn đoán hình ảnh và các văn bản cam kết ký số (Digital Signature).
    *   **Luồng Chuyển khoa / Hội chẩn**: Quy trình số hóa phê duyệt y lệnh chuyển khoa, tổ chức hội chẩn liên khoa hoặc hội chẩn toàn viện đối với ca bệnh nặng.

#### D. Phân Hệ Quản Lý Xét Nghiệm (Laboratory Information System - LIS)
*   **Nhiệm vụ**: Tiếp nhận chỉ định xét nghiệm, điều khiển thiết bị phân tích y khoa, thu thập kết quả và trả về bệnh án.
*   **Giải pháp nghiệp vụ**:
    *   **Barcoding**: Hệ thống in mã vạch (Barcode) định danh ống nghiệm ngay khi lấy mẫu tại phòng lấy mẫu CLS, đảm bảo không nhầm lẫn mẫu giữa các bệnh nhân.
    *   **Kết nối máy xét nghiệm**: Tích hợp giao thức kết nối thiết bị y tế tiêu chuẩn ASTM hoặc HL7 để gửi danh sách xét nghiệm cần chạy vào máy và tự động lấy kết quả trả về cơ sở dữ liệu (Tránh nhập liệu thủ công bằng tay gây sai sót).
    *   **Duyệt kết quả (Validation)**: Kỹ thuật viên xét nghiệm kiểm tra kết quả trên LIS, đánh giá các chỉ số bất thường (được tô màu đỏ cảnh báo) trước khi ký duyệt để trả kết quả về bệnh án điện tử của bác sĩ lâm sàng.

#### E. Phân Hệ Chẩn Đoán Hình Ảnh (Radiology Information System / PACS)
*   **Nhiệm vụ**: Quản lý quy trình chụp chiếu (X-Quang, CT, MRI, Siêu âm) và lưu trữ, hiển thị hình ảnh chuẩn y khoa DICOM.
*   **Giải pháp nghiệp vụ**:
    *   **RIS Workflow**: Tiếp nhận chỉ định từ phòng khám ngoại trú/nội trú -> Xếp hàng chụp -> Kỹ thuật viên chụp ảnh -> Bác sĩ chẩn đoán hình ảnh đọc phim và viết kết quả (Kết luận & Mô tả).
    *   **Tích hợp PACS**: Sử dụng máy chủ lưu trữ hình ảnh chuẩn DICOM. Bác sĩ lâm sàng tại phòng khám chỉ cần click chuột vào link trong bệnh án để mở công cụ xem phim X-quang trực tuyến (Web-based DICOM Viewer) với đầy đủ công cụ đo đạc, chỉnh sáng tối, phóng to thu nhỏ mà không cần in phim nhựa, giúp tiết kiệm chi phí vận hành cho bệnh viện.

#### F. Phân Hệ Dược & Quản Lý Kho (Pharmacy & GPP Inventory)
*   **Nhiệm vụ**: Quản lý xuất-nhập-tồn thuốc, vật tư y tế tiêu chuẩn GPP (Good Pharmacy Practice).
*   **Giải pháp nghiệp vụ**:
    *   **Cấu trúc đa kho**: Quản lý Kho tổng (Nhà thuốc trung tâm), Kho lẻ tại các khoa phòng lâm sàng, Kho nhà thuốc ngoại trú (bán lẻ cho bệnh nhân BHYT/Dịch vụ).
    *   **Kiểm soát chất lượng**: Cảnh báo tự động danh sách thuốc sắp hết hạn sử dụng (FEFO - First Expired, First Out), cảnh báo lượng tồn kho dưới hạn mức tối thiểu, quản lý thuốc kiểm soát đặc biệt (thuốc gây nghiện, hướng thần).
    *   **Cấp phát thuốc nội trú**: Tổng hợp y lệnh thuốc của cả khoa phòng để xuất kho lẻ đi phát cho bệnh nhân hàng ngày, giảm thiểu hao hụt và nhầm lẫn y khoa.

#### G. Phân Hệ Viện Phí & Bảo Hiểm Y Tế (Billing & Claim Integration)
*   **Nhiệm vụ**: Tính toán chi phí khám chữa bệnh, thực hiện thu viện phí ngoại trú/nội trú và xuất cổng giám định BHYT.
*   **Giải pháp nghiệp vụ**:
    *   **Đồng chi trả (Copayment)**: Tự động tính toán số tiền được quỹ BHYT chi trả dựa trên quyền lợi thẻ (80/20, 95/5 hoặc 100%) và hạng bệnh viện. Hỗ trợ thanh toán các dịch vụ kỹ thuật xã hội hóa ngoài danh mục BHYT.
    *   **Quản lý Tạm ứng & Quyết toán**: Theo dõi lịch sử nộp tiền tạm ứng viện phí của bệnh nhân nội trú. Khi xuất viện, hệ thống tự động tổng hợp toàn bộ chi phí thực tế, đối trừ tiền tạm ứng để thu thêm hoặc hoàn trả tiền thừa cho bệnh nhân.
    *   **Liên thông cổng BHYT**: Xuất file XML chuẩn dữ liệu của Bộ Y tế Việt Nam gửi lên cổng giám định BHYT quốc gia nhằm phục vụ công tác thanh quyết toán bảo hiểm.

#### H. Trục Tích Hợp Tiêu Chuẩn (HL7 / FHIR Integration Gateway)
*   **Nhiệm vụ**: Liên thông dữ liệu y tế giữa NovaCare HIS với các hệ thống y tế khác hoặc hồ sơ sức khỏe điện tử cá nhân quốc gia.
*   **Giải pháp nghiệp vụ**:
    *   Thiết lập một API gateway tích hợp dịch chuyển dữ liệu dạng JSON/XML chuẩn HL7 FHIR (Fast Healthcare Interoperability Resources) để chia sẻ tóm tắt bệnh án y khoa khi bệnh nhân chuyển viện.

---

## PHẦN 2: CHI TIẾT HIỆN TRẠNG TRIỂN KHAI HỆ THỐNG (CURRENT SYSTEM STATE)

Đây là tài liệu chi tiết mô tả trạng thái hiện tại của codebase NovaCare HIS, giúp lập trình viên nắm bắt cấu trúc thư mục, cấu hình, logic nghiệp vụ đã chạy thực tế trong DB và hệ thống API.

### 1. Cấu Hình Docker Compose & Căn Bản Hạ Tầng
Tất cả các dịch vụ được triển khai thông qua Docker Compose tại đường dẫn [docker-compose.yml](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/docker-compose.yml). Các cổng dịch vụ được cấu hình như sau:

*   **postgres** (`port 5432`): Database trung tâm chứa các database logic được khởi tạo qua script [init.sql](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/init.sql):
    *   `his_identity_db`: Dịch vụ định danh (Identity Service)
    *   `his_patient_db`: Dịch vụ quản lý bệnh nhân (Patient Service)
    *   `his_master_db`: Dịch vụ dữ liệu danh mục (Master Data Service)
    *   `his_schedule_db`: Dịch vụ lịch làm việc bác sĩ (Schedule Service)
    *   `his_appointment_db`: Dịch vụ đặt lịch hẹn (Appointment Service)
    *   `his_queue_db`: Dịch vụ hàng đợi khám bệnh (Queue Service)
    *   `his_emr_db`: Dịch vụ hồ sơ bệnh án điện tử (EMR Service)
    *   `his_prescription_db`: Dịch vụ kê đơn thuốc (Prescription Service)
    *   `his_pharmacy_db`: Dịch vụ dược – quản lý kho thuốc (Pharmacy Service)
*   **discovery-server** (`port 8761`): Netflix Eureka Server quản lý Service Registry.
*   **api-gateway** (`port 8080`): Định tuyến Spring Cloud Gateway. Cấu hình routes chi tiết tại [application.yaml](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/api-gateway/src/main/resources/application.yaml):
    *   `/api/v1/auth/**`, `/api/v1/admin/**` → `IDENTITY-SERVICE`
    *   `/api/v1/patients/**` → `PATIENT-SERVICE`
    *   `/api/v1/ai/**` → `AI-SERVICE`
    *   `/api/v1/master/**` → `MASTER-DATA-SERVICE`
    *   `/api/v1/schedule/**` → `SCHEDULE-SERVICE`
    *   `/api/v1/appointments/**` → `APPOINTMENT-SERVICE`
    *   `/api/v1/queue/**` → `QUEUE-SERVICE`
    *   `/api/v1/emr/**` → `EMR-SERVICE`
    *   `/api/v1/prescriptions/**` → `PRESCRIPTION-SERVICE`
    *   `/api/v1/pharmacy/**` → `PHARMACY-SERVICE`
    *   `/api/v1/billing/**` → `BILLING-SERVICE`
    *   `/api/v1/notifications/**` → `NOTIFICATION-SERVICE`
    *   `/api/v1/lab/**` → `LAB-SERVICE`
    *   `/api/v1/ris/**` → `RIS-SERVICE`
*   **rabbitmq** (`port 5672`, admin dashboard `15672`): Message Broker trung chuyển sự kiện bất đồng bộ.
*   **redis** (`port 6379`): Caching hệ thống.
*   **ai-service** (`port 8000`): Dịch vụ hỗ trợ y tế tích hợp AI.
*   **identity-service** (`port 8081`): Dịch vụ quản lý xác thực và phân quyền (RBAC).
*   **patient-service** (`port 8082`): Dịch vụ quản lý thông tin bệnh nhân.
*   **master-data-service** (`port 8083`): Dịch vụ danh mục dùng chung (Khoa, Phòng, Thuốc, ICD-10).
*   **schedule-service** (`port 8084`): Dịch vụ lịch làm việc và nghỉ phép bác sĩ.
*   **appointment-service** (`port 8085`): Dịch vụ đặt lịch hẹn khám bệnh.
*   **queue-service** (`port 8086`): Dịch vụ hàng đợi khám bệnh (WebSocket real-time).
*   **emr-service** (`port 8087`): Dịch vụ hồ sơ bệnh án điện tử (Encounter, VitalSigns, Diagnosis, ClinicalNotes).
*   **prescription-service** (`port 8088`): Dịch vụ kê đơn thuốc điện tử.
*   **pharmacy-service** (`port 8089`): Dịch vụ dược – quản lý kho thuốc, nhập kho FEFO, cấp phát đơn thuốc.
*   **billing-service** (`port 8090`): Dịch vụ viện phí thanh toán, quản lý tạm ứng, khấu trừ tự động.
*   **notification-service** (`port 8091`): Dịch vụ thông báo đa kênh (Email, SMS, In-App) với cơ chế mẫu động.
*   **lab-service** (`port 8092`): Dịch vụ xét nghiệm cận lâm sàng (LIS) – quản lý chỉ định, lấy mẫu, chạy kết quả, cảnh báo chỉ số bất thường.
*   **ris-service** (`port 8093`): Dịch vụ chẩn đoán hình ảnh (RIS) – lên lịch chụp, quản lý máy/phòng kỹ thuật, lưu trữ metadata DICOM PACS, kết luận chẩn đoán hình ảnh.

---

### 2. Dịch Vụ Định Danh & Phân Quyền (Identity-Service)

Dịch vụ này quản lý tài khoản người dùng (`UserAccount`), hồ sơ nhân sự y tế (`StaffProfile`) và phân quyền dựa trên vai trò (Role-based Access Control - RBAC).

#### A. Các Lớp Miền Dữ Liệu (Domain Entities)
1.  **UserAccount** (`user_accounts`): Lưu trữ thông tin tài khoản đăng nhập của toàn hệ thống.
    *   Đường dẫn file: [UserAccount.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/domain/UserAccount.java)
    *   Các trường dữ liệu:
        *   `id` (UUID): Khóa chính, sinh tự động dạng UUID.
        *   `username` (String - unique): Tên đăng nhập.
        *   `email` (String - unique): Địa chỉ email.
        *   `password` (String): Mật khẩu đã được mã hóa bằng BCrypt.
        *   `enabled` (boolean): Trạng thái kích hoạt tài khoản.
        *   `roles` (Set<Role>): Tập hợp vai trò (Lưu trong bảng phụ `user_roles`). Các vai trò được định nghĩa trong [Role.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/domain/Role.java) gồm: `ADMIN`, `DOCTOR`, `PATIENT`, `NURSE`, `RECEPTIONIST`, `PHARMACIST`, `LAB_TECH`, `RADIOLOGY_TECH`, `RADIOLOGIST`.
        *   `profileId` (Long): Khóa ngoại tham chiếu sang `StaffProfile` (đối với nhân viên y tế) hoặc hồ sơ bệnh nhân (đối với bệnh nhân).
2.  **StaffProfile** (`staff_profiles`): Lưu trữ thông tin chuyên môn hành chính của bác sĩ/điều dưỡng/nhân viên y tế.
    *   Đường dẫn file: [StaffProfile.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/domain/StaffProfile.java)
    *   Các trường dữ liệu:
        *   `id` (Long): Khóa chính, sinh tự động.
        *   `userAccount` (OneToOne): Quan hệ 1-1 liên kết ngược lại với tài khoản người dùng.
        *   `fullName` (String): Họ và tên thật của nhân viên y tế.
        *   `practitionerLicense` (String - unique): Số chứng chỉ hành nghề y tế do Bộ Y Tế cấp.
        *   `department` (String): Khoa lâm sàng phụ trách (Ví dụ: "Nội khoa", "Ngoại khoa", "Nhi khoa", "Tim mạch").
        *   `roomId` (String): Số phòng làm việc/phòng khám được phân công tại viện.
        *   `phone` (String): Số điện thoại liên hệ nội bộ.
        *   `dateOfBirth` (LocalDate): Ngày tháng năm sinh.
        *   `startDate` (LocalDate): Ngày bắt đầu làm việc tại bệnh viện.
        *   `active` (boolean): Trạng thái hoạt động chuyên môn của nhân sự.

#### B. API RESTful Cung Cấp
*   `POST /api/v1/auth/register` (Tất cả mọi người): Cho phép bệnh nhân đăng ký tài khoản trực tuyến. Tạo một tài khoản `UserAccount` mới mặc định gán Role `PATIENT` và gửi đi sự kiện `UserRegisteredEvent` qua RabbitMQ.
*   `POST /api/v1/auth/login` (Tất cả mọi người): Đăng nhập bằng tài khoản và mật khẩu, trả lời kèm chuỗi JWT Token nếu xác thực thành công.
*   `GET /api/v1/auth/me` (Yêu cầu Authentication): Trích xuất tên tài khoản từ thông tin xác thực JWT trong Security Context, truy vấn xuống database thực trả về chi tiết thông tin tài khoản hiện tại kèm `profileId` tương ứng.
    *   Xem thêm: [AuthController.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/controller/AuthController.java)
*   `POST /api/v1/admin/staff/create` (Bảo vệ bằng `@PreAuthorize("hasRole('ADMIN')")`): Admin thực hiện cấp tài khoản nhân sự y tế mới. Hệ thống đồng thời tạo mới `UserAccount` (mã hóa mật khẩu mặc định), tạo mới bản ghi `StaffProfile` liên kết 1-1, lưu database và cập nhật ngược lại `profileId` cho `UserAccount` để đảm bảo tính nhất quán dữ liệu.
    *   Xem thêm: [AdminController.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/controller/AdminController.java)

#### C. Database Seeder Khởi Tạo Hệ Thống
Lớp [DatabaseSeeder.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/config/DatabaseSeeder.java) tự động kiểm tra sự tồn tại của quản trị viên cao cấp khi microservice khởi động. Nếu chưa có, hệ thống tự động gieo dữ liệu tài khoản quản trị mẫu:
*   **Tên đăng nhập**: `admin`
*   **Mật khẩu**: `admin123` (Được mã hóa BCrypt an toàn)
*   **Vai trò**: `ADMIN`
*   **Email**: `admin@novacare.vn`

---

### 3. Dịch Vụ Quản Lý Bệnh Nhân (Patient-Service)

Dịch vụ này chịu trách nhiệm quản lý thông tin bệnh nhân và toàn bộ lịch sử các lượt khám bệnh lâm sàng (Encounters).

#### A. Các Lớp Miền Dữ Liệu (Domain Entities)
1.  **Patient** (`patients`): Lưu trữ thông tin hành chính, bảo hiểm của bệnh nhân.
    *   Đường dẫn file: [Patient.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/patient-service/src/main/java/com/hospital/patientservice/domain/Patient.java)
    *   Các trường dữ liệu:
        *   `id` (Long): Khóa chính tự tăng.
        *   `patientCode` (String - unique): Mã bệnh nhân chuẩn HIS (Ví dụ: `BN-2026-00001`), tự sinh thông qua lớp [PatientCodeGenerator.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/patient-service/src/main/java/com/hospital/patientservice/util/PatientCodeGenerator.java).
        *   `userAccountId` (String - unique): Lưu trữ khóa ngoại là ID của `UserAccount` (đối với bệnh nhân đăng ký tài khoản online tự động).
        *   `fullName` (String): Họ và tên đầy đủ.
        *   `dateOfBirth` (LocalDate): Ngày tháng năm sinh.
        *   `status` (Enum - PatientStatus): Trạng thái hồ sơ gồm:
            *   `ACTIVE`: Hồ sơ đầy đủ, hoạt động bình thường.
            *   `PENDING_SETUP`: Bệnh nhân đăng ký tài khoản online nhưng chưa bổ sung CCCD/BHYT tại bệnh viện.
            *   `INACTIVE`: Tài khoản tạm dừng.
        *   `gender` (String): Giới tính.
        *   `phone` (String - unique): Số điện thoại bệnh nhân.
        *   `email` (String): Địa chỉ email.
        *   `address` (String): Địa chỉ thường trú.
        *   `cccd` (String - unique): Số Căn cước công dân.
        *   `bhyt` (String - unique): Số thẻ Bảo hiểm y tế.
        *   `bloodType` (String): Nhóm máu.
        *   `emergencyContact` (String): Số điện thoại liên hệ khẩn cấp.
        *   `createdAt` (LocalDateTime): Ngày giờ khởi tạo hồ sơ bệnh án.
2.  **Encounter** (`encounters`): Lượt khám bệnh (Mỗi lần bệnh nhân đến bệnh viện khám là 1 Encounter).
    *   Đường dẫn file: [Encounter.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/patient-service/src/main/java/com/hospital/patientservice/domain/Encounter.java)
    *   Các trường dữ liệu:
        *   `id` (Long): Khóa chính tự tăng.
        *   `patient` (ManyToOne): Liên kết nhiều lượt khám về một bệnh nhân duy nhất.
        *   `doctorId` (Long): ID bác sĩ phụ trách điều trị (Liên kết chéo đến `StaffProfile` của identity-service).
        *   `reasonForVisit` (String): Lý do khám bệnh.
        *   `bloodPressure` (String): Chỉ số Huyết áp (Ví dụ: "120/80 mmHg").
        *   `heartRate` (Integer): Chỉ số Nhịp tim (lần/phút).
        *   `temperature` (Double): Chỉ số Nhiệt độ cơ thể (°C).
        *   `weight` (Double): Chỉ số Cân nặng (kg).
        *   `diagnosis` (String): Chẩn đoán bệnh chính của bác sĩ.
        *   `icd10Code` (String): Mã bệnh chuẩn ICD-10 liên kết.
        *   `notes` (String): Ghi chú dặn dò hoặc bệnh sử phụ.
        *   `encounterTime` (LocalDateTime): Thời gian mở lượt khám.

#### B. API RESTful Cung Cấp
*   `GET /api/v1/patients`: Lấy danh sách toàn bộ bệnh nhân trên hệ thống.
*   `GET /api/v1/patients/{id}`: Xem thông tin chi tiết một hồ sơ bệnh nhân theo ID chính.
*   `GET /api/v1/patients/search?query=...`: Tìm kiếm bệnh nhân theo Tên, Mã bệnh nhân, Số điện thoại hoặc CCCD.
*   `POST /api/v1/patients/register` (Tất cả mọi người): Đăng ký bệnh nhân trực tiếp tại quầy hành chính.
    *   **Logic chống trùng lặp (Deduplication Check)**: Kiểm tra kỹ xem CCCD hoặc BHYT nhập vào đã tồn tại trong Database chưa. Nếu trùng, ném ra ngoại lệ `PatientAlreadyExistsException` (phản hồi HTTP 409 Conflict) kèm mã bệnh nhân đang sở hữu thông tin trùng này, giúp nhân viên hành chính truy vết tìm kiếm lại hồ sơ cũ, loại bỏ rác dữ liệu.
*   `GET /api/v1/patients/{id}/records`: Lấy toàn bộ danh sách lịch sử lượt khám bệnh của bệnh nhân.
    *   Xem thêm: [PatientController.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/patient-service/src/main/java/com/hospital/patientservice/controller/PatientController.java)
*   `POST /api/v1/patients/{id}/records`: Tạo thêm lượt khám bệnh mới cho bệnh nhân y tế.

---

### 4. Cơ Chế Đồng Bộ Hóa Qua RabbitMQ Message Broker

Khi một bệnh nhân tự đăng ký tài khoản trực tuyến (online) thông qua giao diện frontend, luồng đồng bộ dữ liệu xảy ra bất đồng bộ như sau:

```
[identity-service] (Tạo UserAccount: Role PATIENT)
        │
        ▼ (Gửi UserRegisteredEvent JSON)
[Exchange: novacare.patient.exchange] (Routing Key: patient.user.registered)
        │
        ▼ (Định tuyến đến Queue)
[Queue: patient-registration-queue] (Durable)
        │
        ▼ (Lắng nghe & Tiêu thụ Event)
[patient-service] (Consumer: PatientRegistrationListener)
        │
        ▼ (Logic: handleUserRegisteredEvent)
[Tạo Patient Record] (Trạng thái: PENDING_SETUP, Sinh mã bệnh nhân BN-YYYY-XXXXX)
```

*   **Publisher**: Lớp [UserRegisteredEventPublisher.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/messaging/UserRegisteredEventPublisher.java) sử dụng `RabbitTemplate` gửi đối tượng dữ liệu sự kiện đã tuần tự hóa dạng JSON sang exchange `novacare.patient.exchange` với routing key `patient.user.registered`.
*   **Consumer**: Lớp [PatientRegistrationListener.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/patient-service/src/main/java/com/hospital/patientservice/messaging/PatientRegistrationListener.java) dùng `@RabbitListener` lắng nghe queue `patient-registration-queue`. Khi nhận được thông điệp, listener gọi dịch vụ xử lý tạo ngay một hồ sơ bệnh nhân thô dạng `PENDING_SETUP` với mã số HIS sinh tự động.
*   **Durable & Dead Letter Queue (DLQ)**: Queue được thiết lập Durable để tránh mất mát dữ liệu khi hạ tầng khởi động lại. Lắng nghe cấu hình có hỗ trợ dead-letter-exchange `novacare.dlx` nhằm hứng các message lỗi nghiệp vụ để xử lý lại sau (Retry logic).

---

### 5. Dịch Vụ Trợ Lý Y Tế AI (AI-Service)
*   **Công nghệ**: Python FastAPI, thư viện `google-generativeai`, tích hợp dịch vụ Eureka Registry tự động qua `py_eureka_client`.
*   **Tính năng**: Endpoint `POST /api/v1/ai/chat` tiếp nhận tin nhắn từ người dùng, gọi trực tiếp mô hình ngôn ngữ lớn `gemini-1.5-pro-latest` với prompt định hình sẵn vai trò trợ lý y khoa chuyên nghiệp, hỗ trợ tư vấn thông tin sức khỏe cơ bản. Tích hợp mock fallback hoạt động bình thường khi thiếu biến môi trường `GEMINI_API_KEY`.
    *   Xem thêm: [main.py](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/ai-service/main.py)

---

### 7. Dịch Vụ Dữ Liệu Danh Mục (Master Data Service — Phase 2)

*   **Port**: 8083 | **Database**: `his_master_db`
*   **Entities**: `Department`, `Room`, `Specialty`, `Icd10Code`, `ServiceCatalog`, `Medicine` (danh mục thuốc)
*   **API chính**: CRUD `/api/v1/master/departments`, `/api/v1/master/rooms`, `/api/v1/master/medicines`, `/api/v1/master/icd10`, `/api/v1/master/services`
*   **Seed data**: 10 khoa, 20 phòng khám, 11 loại thuốc, 200+ mã ICD-10

---

### 8. Dịch Vụ Lịch Làm Việc (Schedule Service — Phase 2)

*   **Port**: 8084 | **Database**: `his_schedule_db`
*   **Entities**: `DoctorSchedule` (lịch theo ngày/ca), `DoctorLeave` (nghỉ phép)
*   **API chính**: `GET /api/v1/schedule/doctors/{doctorId}`, `POST /api/v1/schedule`, `POST /api/v1/schedule/leave`
*   **Feign**: Gọi `IDENTITY-SERVICE` để lấy tên/thông tin bác sĩ

---

### 9. Dịch Vụ Đặt Lịch Hẹn (Appointment Service — Phase 2)

*   **Port**: 8085 | **Database**: `his_appointment_db`
*   **Entities**: `Appointment` (mã AP-YYYY-XXXXX, trạng thái: PENDING → CONFIRMED → CHECKED_IN → COMPLETED / CANCELLED / NO_SHOW)
*   **API chính**: `POST /api/v1/appointments`, `GET /api/v1/appointments/patient/{id}`, `GET /api/v1/appointments/doctor/{id}`, `PUT /api/v1/appointments/{id}/status`
*   **Feign**: Gọi `PATIENT-SERVICE` và `IDENTITY-SERVICE`
*   **Event phát**: `AppointmentCheckedInEvent` → Queue Service tạo số thứ tự

---

### 10. Dịch Vụ Hàng Đợi Khám Bệnh (Queue Service — Phase 2)

*   **Port**: 8086 | **Database**: `his_queue_db`
*   **Entities**: `QueueTicket` (số thứ tự, priority, trạng thái: WAITING → CALLED → IN_PROGRESS → COMPLETED / SKIPPED)
*   **Priority**: 1=Cấp cứu, 2=Trẻ em/Người cao tuổi, 3=Có lịch hẹn, 4=Thường
*   **API chính**: `POST /api/v1/queue/checkin`, `GET /api/v1/queue/doctor/{doctorId}`, `PUT /api/v1/queue/ticket/{id}/status`
*   **WebSocket**: STOMP over SockJS tại `/ws-queue`, broadcast đến `/topic/queue/{doctorId}`

---

### 11. Dịch Vụ Hồ Sơ Bệnh Án Điện Tử (EMR Service — Phase 3)

*   **Port**: 8087 | **Database**: `his_emr_db`
*   **Entities**:
    *   `Encounter` (mã EMR-YYYY-XXXXX, trạng thái: IN_PROGRESS → COMPLETED)
    *   `VitalSigns` (chiều cao, cân nặng, BMI, nhiệt độ, mạch, huyết áp)
    *   `Diagnosis` (chẩn đoán chính/phụ, liên kết ICD-10)
    *   `ClinicalNote` (Subjective, Objective, Assessment, Plan – SOAP)
*   **API chính**: `POST /api/v1/emr/encounters`, `PUT /api/v1/emr/encounters/{id}/complete`, `POST /api/v1/emr/encounters/{id}/vitals`, `POST /api/v1/emr/encounters/{id}/diagnoses`, `POST /api/v1/emr/encounters/{id}/notes`
*   **Feign**: Gọi `PATIENT-SERVICE`, `IDENTITY-SERVICE`, `APPOINTMENT-SERVICE`, `MASTER-DATA-SERVICE`
*   **Event phát**: `EncounterStartedEvent`, `EncounterCompletedEvent` → RabbitMQ

---

### 12. Dịch Vụ Kê Đơn Thuốc (Prescription Service — Phase 3)

*   **Port**: 8088 | **Database**: `his_prescription_db`
*   **Entities**:
    *   `Prescription` (mã RX-YYYY-XXXXX, trạng thái: PENDING → DISPENSED / CANCELLED)
    *   `PrescriptionItem` (thuốc, liều lượng, tần suất, số ngày, hướng dẫn sử dụng)
*   **API chính**: `POST /api/v1/prescriptions`, `GET /api/v1/prescriptions/encounter/{encounterId}`, `GET /api/v1/prescriptions/patient/{patientId}`, `GET /api/v1/prescriptions/status/{status}`
*   **Feign**: Gọi `PATIENT-SERVICE`, `IDENTITY-SERVICE`, `MASTER-DATA-SERVICE`
*   **Event phát**: `PrescriptionCreatedEvent` → RabbitMQ (`prescription.exchange`)

---

### 13. Dịch Vụ Dược – Quản Lý Kho Thuốc (Pharmacy Service — Phase 4A)

*   **Port**: 8089 | **Database**: `his_pharmacy_db`
*   **Entities**:
    *   `Medicine` (bản sao cục bộ danh mục thuốc từ Master Data)
    *   `InventoryBatch` (lô hàng: số lô, số lượng, tồn còn lại, hạn dùng, nhà cung cấp)
    *   `DispenseRecord` (phiếu cấp phát header)
    *   `DispenseItem` (dòng chi tiết: lô, số lượng, đơn giá)
    *   `InventoryTransaction` (audit log: RECEIVE / DISPENSE / EXPIRED / ADJUST)
*   **API chính**:
    *   `POST /api/v1/pharmacy/dispense` – Xuất kho & cấp phát đơn thuốc
    *   `GET /api/v1/pharmacy/dispense/prescription/{id}` – Lịch sử cấp phát
    *   `POST /api/v1/pharmacy/inventory/receive` – Nhập kho lô mới
    *   `GET /api/v1/pharmacy/inventory/medicine/{medicineId}` – Lô khả dụng FEFO
    *   `GET /api/v1/pharmacy/inventory/low-stock` – Cảnh báo tồn thấp
    *   `GET /api/v1/pharmacy/inventory/expiring` – Lô sắp hết hạn
    *   `GET /api/v1/pharmacy/medicines` – Danh sách thuốc + tồn kho
*   **FEFO Logic**: Tự động chọn lô hàng có hạn dùng sớm nhất khi cấp phát để giảm thiểu hao hụt thuốc.
*   **Cron Job**: `@Scheduled(cron = "0 0 1 * * *")` – Tự động expire lô hàng hết hạn lúc 1:00 AM mỗi ngày.
*   **Feign**: Gọi `PRESCRIPTION-SERVICE`, `MASTER-DATA-SERVICE`, `IDENTITY-SERVICE`
*   **Event lắng nghe**: `PrescriptionCreatedEvent` từ `prescription.exchange`
*   **Event phát**: `PrescriptionDispensedEvent` → `billing.exchange`
*   **Unit Tests**: 8 tests – 0 failures (BUILD SUCCESS)

---

### 14. Dịch Vụ Thanh Toán & Viện Phí (Billing Service — Phase 4B)

*   **Port**: 8090 | **Database**: `his_billing_db`
*   **Entities**:
    *   `Invoice` (hóa đơn viện phí: mã INV-YYYY-XXXXX, trạng thái PENDING / PAID / CANCELLED / OVERDUE)
    *   `InvoiceItem` (dòng chi phí: dịch vụ khám, thuốc, xét nghiệm, loại reference)
    *   `Payment` (giao dịch thanh toán: phương thức CASH / TRANSFER / CARD, số tiền, ngày trả)
    *   `PatientDeposit` (khoản tạm ứng: nộp thêm, khấu trừ, hoàn trả)
*   **API chính**:
    *   `POST /api/v1/billing/invoices/encounter/{id}` – Tạo hóa đơn cho đợt khám EMR
    *   `POST /api/v1/billing/payments` – Thanh toán viện phí hóa đơn
    *   `POST /api/v1/billing/deposits` – Nộp tiền tạm ứng của bệnh nhân
    *   `GET /api/v1/billing/invoices/patient/{patientId}` – Tra cứu danh sách hóa đơn cá nhân
*   **RabbitMQ**: Lắng nghe `EncounterCompletedEvent` (tạo hóa đơn khám lâm sàng), `PrescriptionDispensedEvent` (thêm chi phí thuốc vào hóa đơn), và `LabResultReadyEvent` (thêm chi phí xét nghiệm).
*   **Cron Job**: Hàng đêm quét và cập nhật trạng thái `OVERDUE` cho các hóa đơn quá hạn nợ 30 ngày.

---

### 15. Dịch Vụ Thông Báo Tập Trung (Notification Service — Phase 4C)

*   **Port**: 8091 | **Database**: `his_notification_db`
*   **Entities**:
    *   `Notification` (thông điệp chi tiết: người nhận, kênh EMAIL / SMS / IN_APP, tiêu đề, nội dung, trạng thái)
    *   `NotificationTemplate` (mẫu thông báo động hỗ trợ placeholder)
*   **API chính**:
    *   `GET /api/v1/notifications` – Hộp thư thông báo cá nhân (phân trang, đánh dấu đã đọc)
    *   `GET /api/v1/notifications/unread-count` – Số thông báo chưa đọc
    *   `POST /api/v1/notifications/admin/send` – ADMIN gửi thông báo trực tiếp
*   **RabbitMQ**: Tiêu thụ các sự kiện:
    *   `AppointmentCreatedEvent` → Gửi Email xác nhận lịch hẹn thành công.
    *   `PrescriptionDispensedEvent` → Gửi thông báo In-App đơn thuốc đã cấp phát.
    *   `InvoiceCreatedEvent` / `PaymentReceivedEvent` → Gửi SMS/Email hóa đơn viện phí.
*   **Cron Job**: Quét và gửi lại tự động các thông báo gửi lỗi (`FAILED`) tối đa 3 lần.

---

### 16. Dịch Vụ Xét Nghiệm Lâm Sàng (Laboratory Service - LIS — Phase 5A)

*   **Port**: 8092 | **Database**: `his_lab_db`
*   **Entities**:
    *   `LabTestCatalog` (danh mục xét nghiệm: đơn vị, khoảng tham chiếu, đơn giá)
    *   `LabOrder` (yêu cầu chỉ định: mã LAB-YYYY-XXXXX, ưu tiên, trạng thái)
    *   `LabSample` (mẫu bệnh phẩm: mã vạch SMP-XXXXXX, dụng cụ chứa, vị trí lưu trữ)
    *   `LabResult` (chỉ số đo được, kết luận chuyên môn, duyệt kết quả)
*   **API chính**:
    *   `POST /api/v1/lab/orders` – Bác sĩ ra chỉ định xét nghiệm lâm sàng
    *   `PUT /api/v1/lab/orders/{id}/collect` – Lấy mẫu bệnh phẩm
    *   `POST /api/v1/lab/orders/{id}/results` – Nhập kết quả đo đạc & duyệt kết quả
    *   `GET /api/v1/lab/orders/encounter/{encounterId}` – Xem các xét nghiệm của đợt khám
*   **Quy trình nghiệp vụ**:
    *   Trạng thái chuyển dịch: `ORDERED` (Chỉ định) → `COLLECTED` (Lấy mẫu) → `IN_PROGRESS` (Đang chạy máy) → `COMPLETED` (Đã duyệt kết quả).
    *   **Khoảng quy chiếu**: Tự động parse và so khớp kết quả đo đạc để đánh dấu nhãn `HIGH` (vượt giới hạn trên), `LOW` (dưới giới hạn dưới) hoặc `CRITICAL` (mức báo động đỏ y khoa).
    *   **RabbitMQ**: Phát `LabResultReadyEvent` sang `billing-service` để tự động cộng phí viện phí xét nghiệm.
*   **Unit Tests**: 10 tests – 0 failures (BUILD SUCCESS)

---

### 6. Ứng Dụng Giao Diện Người Dùng (Frontend React & Ant Design)

Giao diện người dùng được thiết kế theo phong cách **Glassmorphism**, sử dụng thư viện UI Components **Ant Design**.

*   **Quản Lý Đăng Nhập & Hồ Sơ (AuthContext)**: Lớp [AuthContext.jsx](file:///d:/HTTT18B/KLTN/NovaCare_v2/frontend/src/context/AuthContext.jsx) lưu trữ trạng thái người dùng đăng nhập trong Context và đồng bộ vào LocalStorage. Khi đăng nhập thành công, tự động gọi API `/me` để lấy thông tin thực và gán quyền. Hàm `logout()` xóa sạch bộ nhớ đệm và token y tế để đảm bảo an toàn.
*   **Menu & Định Tuyến Phân Quyền (RBAC)** — `Sidebar.jsx` hiển thị menu theo vai trò:
    *   `ADMIN`: Dashboard, Quản lý Master Data (Khoa, Phòng, Thuốc, ICD-10), Nhân sự, Người dùng.
    *   `DOCTOR`: Dashboard, Bệnh nhân, Lịch hẹn, Hàng đợi, Khám bệnh (EMR), Kê đơn.
    *   `RECEPTIONIST`: Dashboard, Lịch hẹn, Hàng đợi.
    *   `PATIENT`: Dashboard, Lịch hẹn của tôi, Đơn thuốc của tôi.
    *   `PHARMACIST`: Cấp phát thuốc, Quản lý tồn kho.
*   **Bảo vệ URL (ProtectedRoute)**: Chặn truy cập thủ công. Người dùng không có quyền sẽ thấy màn hình `403 Forbidden`.
*   **Trang Admin**:
    *   `StaffManagement`: Form tạo mới & danh sách nhân sự y tế.
    *   `UserManagement`: Danh sách tài khoản người dùng.
    *   `MasterDataManagement`: CRUD Khoa, Phòng, Dịch vụ, Thuốc, ICD-10.
*   **Trang Doctor**:
    *   `DoctorSchedule`: Xem lịch làm việc tuần.
    *   `DoctorQueue`: Hàng đợi bệnh nhân theo phòng khám (WebSocket real-time).
    *   `EMRExamination`: Khám bệnh – ghi VitalSigns, Diagnosis, ClinicalNotes (SOAP), kê đơn thuốc.
    *   `DoctorPatients`: Danh sách & lịch sử bệnh nhân đã khám.
*   **Trang Receptionist**:
    *   `AppointmentManagement`: Quản lý lịch hẹn, xác nhận, check-in.
    *   `QueueManagement`: Màn hình điều phối hàng đợi.
*   **Trang Patient**:
    *   `PatientAppointments`: Đặt lịch hẹn trực tuyến, xem lịch hẹn hiện tại.
    *   `PatientPrescriptions`: Xem danh sách đơn thuốc cá nhân.
*   **Trang Pharmacist**:
    *   `PharmacistDashboard`: Danh sách đơn thuốc PENDING, modal cấp phát FEFO tự động, xác nhận/từ chối.
    *   `PharmacyInventory`: Danh sách tồn kho, drawer chi tiết lô hàng, modal nhập kho mới.

---

## PHẦN 3: HƯỚNG DẪN KIỂM THỬ VẬN HÀNH & KẾ HOẠCH PHÁT TRIỂN TIẾP THEO

### 1. Quy Trình Khởi Động & Kiểm Tra Trạng Thái
Để khởi động toàn bộ cụm dịch vụ NovaCare HIS tại môi trường phát triển cục bộ, thực hiện lần lượt các bước sau:

#### A. Khởi động các Service Backend (Docker Compose)
Mở terminal tại thư mục `backend` (`d:\HTTT18B\KLTN\NovaCare_v2\backend`) và chạy lệnh:
```bash
docker-compose up -d --build
```
Kiểm tra trạng thái hoạt động của các container:
```bash
docker ps
```
Đảm bảo tất cả các container (`novacare-postgres`, `novacare-discovery-server`, `novacare-api-gateway`, `novacare-identity-service`, `novacare-patient-service`, `novacare-ai-service`, `novacare-rabbitmq`, `novacare-redis`) đều ở trạng thái `healthy` hoặc `Up`.

#### B. Kiểm tra hoạt động của Message Broker RabbitMQ
Truy cập dashboard quản trị RabbitMQ tại địa chỉ `http://localhost:15672` (Tài khoản: `guest` / Mật khẩu: `guest`). Đảm bảo exchange `novacare.patient.exchange` và queue `patient-registration-queue` đã tự động khai báo và bind thành công với routing key `patient.user.registered`.

#### C. Chạy và Trải Nghiệm Frontend React
Mở terminal tại thư mục `frontend` (`d:\HTTT18B\KLTN\NovaCare_v2\frontend`) và chạy lệnh phát triển:
```bash
npm run dev
```
Truy cập ứng dụng tại `http://localhost:5173/login`.

---

### 2. Các Luồng Kiểm Thử Tích Hợp Lâm Sàng (Integration Test Scenarios)

1.  **Kiểm Thử Tạo Tài Khoản Admin & RBAC**:
    *   Đăng nhập bằng tài khoản Quản trị mặc định: `admin` / `admin123`.
    *   Kiểm tra xem Sidebar có xuất hiện mục **Quản trị hệ thống** không. Click thử vào để xem giao diện Glassmorphism.
2.  **Kiểm Thử Quy Trình Đăng Ký Nhân Viên Y Tế (Staff Provisioning)**:
    *   Tại mục **Quản trị hệ thống**, nhập thông tin tạo tài khoản Bác sĩ mới (Chọn vai trò `DOCTOR`, nhập Tên bác sĩ, Số chứng chỉ hành nghề, khoa "Tim mạch", phòng khám "P102").
    *   Đăng xuất tài khoản Admin, đăng nhập lại bằng thông tin tài khoản Bác sĩ vừa tạo.
    *   Kiểm tra: Bác sĩ không được nhìn thấy menu **Quản trị hệ thống**, truy cập URL thủ công `/admin/settings` phải bị chặn và hiển thị màn hình 403 Forbidden.
3.  **Kiểm Thử Quy Trình Tự Đăng Ký Bệnh Nhân Online & RabbitMQ Event**:
    *   Tại trang đăng nhập `/login`, nhấn nút **Đăng ký** để tạo một tài khoản bệnh nhân mới.
    *   Sau khi đăng ký thành công, hãy kiểm tra log của container `novacare-patient-service` bằng lệnh:
        ```bash
        docker logs novacare-patient-service --tail 100
        ```
    *   Đảm bảo nhìn thấy log: `[Listener] Nhận event từ queue: userId=...` và `[PatientService] Tạo hồ sơ chờ cập nhật: patientCode=BN-...`
    *   Kiểm tra database bảng `patients` của database `his_patient_db`. Xác nhận bản ghi bệnh nhân mới đã được tạo với trạng thái `PENDING_SETUP`.
4.  **Kiểm Thử Logic Chống Trùng Lặp (Deduplication Check)**:
    *   Gọi thử API `POST /api/v1/patients/register` trực tiếp qua Postman hoặc công cụ kiểm thử với thông tin trùng số CCCD hoặc số BHYT đã tồn tại trong cơ sở dữ liệu.
    *   Xác nhận API trả về HTTP Status `409 Conflict` kèm thông điệp báo lỗi chi tiết hiển thị rõ Mã bệnh nhân cũ sở hữu số CCCD này.

---

### 3. Kế Hoạch Phát Triển Các Hạng Mục Tiếp Theo (Next Implementation Steps)

#### ✅ ĐÃ HOÀN THÀNH — Phase 1: Foundation
*   Identity Service, Patient Service, AI Service, API Gateway, Discovery Server, RabbitMQ, Redis.
*   Frontend: Login/Register, RBAC Dashboard, Admin (User Management, Staff Management).

#### ✅ ĐÃ HOÀN THÀNH — Phase 2: Operational Workflow
*   **Master Data Service** (port 8083): Department, Room, Specialty, ICD-10, ServiceCatalog, Medicine (Catalog).
*   **Schedule Service** (port 8084): DoctorSchedule, DoctorLeave.
*   **Appointment Service** (port 8085): Appointment booking, check-in, Feign calls đến Patient & Identity.
*   **Queue Service** (port 8086): QueueTicket, WebSocket real-time gọi số thứ tự.
*   Frontend: Patient (Đặt lịch, xem lịch hẹn), Receptionist (Quản lý lịch hẹn, check-in, hàng đợi), Doctor (Xem lịch, hàng đợi).

#### ✅ ĐÃ HOÀN THÀNH — Phase 3: Clinical Workflow
*   **EMR Service** (port 8087): Encounter (số thứ tự EMR-YYYY-XXXXX), VitalSigns, Diagnosis (ICD-10), ClinicalNotes (SOAP). Phát sự kiện `EncounterStartedEvent`, `EncounterCompletedEvent`.
*   **Prescription Service** (port 8088): Prescription (số đơn RX-YYYY-XXXXX), PrescriptionItems. Phát sự kiện `PrescriptionCreatedEvent`. API lọc đơn theo trạng thái hỗ trợ Dược.
*   Frontend: Doctor (Khám bệnh EMR đầy đủ, kê đơn thuốc), Patient (Xem đơn thuốc).

#### ✅ ĐÃ HOÀN THÀNH — Phase 4A: Pharmacy Service
*   **Pharmacy Service** (port 8089): Quản lý kho thuốc theo lô (FEFO), nhập kho, cấp phát đơn thuốc, audit log giao dịch, cron job tự expire lô hàng.
    *   Entities: `Medicine`, `InventoryBatch`, `DispenseRecord`, `DispenseItem`, `InventoryTransaction`.
    *   Flyway V1 (schema) + V2 (11 thuốc mẫu, 7 lô hàng seed data).
    *   Unit Tests: 8/8 passed.
    *   RabbitMQ: Lắng nghe `PrescriptionCreatedEvent`, phát `PrescriptionDispensedEvent` → `billing.exchange`.
*   Frontend: Pharmacist (Dashboard cấp phát FEFO, Quản lý tồn kho, Nhập kho).

#### ✅ ĐÃ HOÀN THÀNH — Phase 4B: Billing Service
*   **Mục tiêu**: Tính tiền tự động khi hoàn thành lượt khám và cấp phát thuốc.
*   **Backend** (`billing-service`, port 8090, database `his_billing_db`):
    *   Lắng nghe `PrescriptionDispensedEvent` và `LabResultReadyEvent` để cộng dồn chi phí.
    *   Lắng nghe `EncounterCompletedEvent` để tạo hóa đơn khám lâm sàng.
    *   Hỗ trợ quản lý tiền tạm ứng (`PatientDeposit`) và thanh toán (`Payment`).
*   **Frontend**: Accountant Dashboard (Duyệt thu viện phí, quản lý tiền tạm ứng) và Patient Billing (Xem hóa đơn cá nhân).

#### ✅ ĐÃ HOÀN THÀNH — Phase 4C: Notification Service
*   **Mục tiêu**: Gửi email/SMS thông báo xác nhận lịch hẹn, nhắc lịch khám cho bệnh nhân.
*   **Backend** (`notification-service`, port 8091, database `his_notification_db`):
    *   Tiêu thụ các sự kiện đặt lịch hẹn, viện phí, cấp đơn thuốc.
    *   Mẫu thông báo động, cơ chế gửi lại tự động khi gặp lỗi.
*   **Frontend**: NotificationsPage (Hộp thư cá nhân, quản lý mẫu gửi ADMIN) và Header Notification dropdown bell.

#### ✅ ĐÃ HOÀN THÀNH — Phase 5A: Laboratory Information System (LIS)
*   **Mục tiêu**: Quản lý chỉ định, thu mẫu bệnh phẩm, phân tích đo đạc và duyệt trả kết quả xét nghiệm lâm sàng.
*   **Backend** (`lab-service`, port 8092, database `his_lab_db`):
    *   Tự động phát hiện bất thường và cảnh báo chỉ số nguy kịch (`CRITICAL`).
    *   Liên kết viện phí tức thời thông qua sự kiện `LabResultReadyEvent`.
*   **Frontend**:
    *   Doctor: Chỉ định cận lâm sàng ngay trong EMR, xem kết quả có cảnh báo màu.
    *   Lab Technician Dashboard: Quản lý vòng đời mẫu bệnh phẩm và nhập kết quả đo.
    *   Patient: Trang tra cứu kết quả cá nhân đính kèm file phiếu kết quả chi tiết.

#### 🔜 BƯỚC TIẾP THEO — Phase 5B: Radiology Information System (RIS/PACS)
*   **Mục tiêu**: Quản lý chỉ định và trả kết quả chẩn đoán hình ảnh (Siêu âm, X-quang, MRI).
*   **Phần việc Backend**:
    *   Tích hợp PACS server mô phỏng lưu trữ ảnh chuẩn DICOM.
    *   API trả về kết luận, mô tả hình ảnh và link DICOM Viewer.
*   **Phần việc Frontend**:
    *   Giao diện Kỹ thuật viên chụp chiếu (RIS Dashboard).
    *   Giao diện Bác sĩ chẩn đoán hình ảnh viết kết luận.
    *   Tích hợp trình xem DICOM Web trực quan.
