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
        GW -->|Route & Service Discovery| PT_S[patient-service: 8082]
        GW -->|Route| AI_S[ai-service: 8000]
        
        EUR[discovery-server: 8761] <-->|Register & Discover| GW
        EUR <-->|Register & Discover| ID_S
        EUR <-->|Register & Discover| PT_S
        EUR <-->|Register & Discover| AI_S
    end

    subgraph Data & Messaging Layer
        ID_S -->|JDBC| DB[(PostgreSQL: 5432)]
        PT_S -->|JDBC| DB
        
        ID_S -->|Publish UserRegisteredEvent| RMQ{RabbitMQ Broker: 5672}
        RMQ -->|Consume Event| PT_S
        
        ID_S <-->|Session Cache & Token Blacklist| RED[(Redis Cache: 6379)]
        PT_S <-->|Metadata & Query Cache| RED
    end

    subgraph External Integrations
        AI_S -->|Generative Text AI| GEM[Gemini API v1.5 Pro]
    end
    
    classDef service fill:#e1f5fe,stroke:#01579b,stroke-width:2px;
    classDef database fill:#e8f5e9,stroke:#1b5e20,stroke-width:2px;
    classDef broker fill:#fff3e0,stroke:#e65100,stroke-width:2px;
    
    class GW,ID_S,PT_S,AI_S,EUR service;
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

*   **postgres** (`port 5432`): Database trung tâm chứa 3 database logic được khởi tạo qua script [init.sql](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/init.sql):
    *   `his_identity_db`: Cơ sở dữ liệu cho dịch vụ định danh.
    *   `his_patient_db`: Cơ sở dữ liệu cho dịch vụ quản lý bệnh nhân.
    *   `his_appointment_db`: Cơ sở dữ liệu chuẩn bị cho dịch vụ đặt lịch hẹn.
*   **discovery-server** (`port 8761`): Netflix Eureka Server quản lý Service Registry.
*   **api-gateway** (`port 8080`): Định tuyến Spring Cloud Gateway. Cấu hình routes chi tiết tại [application.yaml](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/api-gateway/src/main/resources/application.yaml):
    *   Đường dẫn `/api/v1/auth/**` và `/api/v1/admin/**` trỏ đến `IDENTITY-SERVICE`.
    *   Đường dẫn `/api/v1/patients/**` trỏ đến `PATIENT-SERVICE`.
*   **rabbitmq** (`port 5672`, admin dashboard `15672`): Message Broker trung chuyển dữ liệu đăng ký bệnh nhân.
*   **redis** (`port 6379`): Caching hệ thống.
*   **ai-service** (`port 8000`): Dịch vụ hỗ trợ y tế tích hợp AI.
*   **identity-service** (`port 8081`): Dịch vụ quản lý xác thực và phân quyền (RBAC).
*   **patient-service** (`port 8082`): Dịch vụ quản lý thông tin bệnh nhân và lượt khám bệnh.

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
        *   `roles` (Set<Role>): Tập hợp vai trò (Lưu trong bảng phụ `user_roles`). Các vai trò được định nghĩa trong [Role.java](file:///d:/HTTT18B/KLTN/NovaCare_v2/backend/identity-service/src/main/java/com/hospital/identityservice/domain/Role.java) gồm: `ADMIN`, `DOCTOR`, `PATIENT`, `NURSE`, `RECEPTIONIST`, `PHARMACIST`, `LAB_TECH`.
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

### 6. Ứng Dụng Giao Diện Người Dùng (Frontend React & Ant Design)

Giao diện người dùng được thiết kế tỉ mỉ, mượt mà theo phong cách **Glassmorphism**, sử dụng thư viện UI Components **Ant Design**.

*   **Quản Lý Đăng Nhập & Hồ Sơ (AuthContext)**: Lớp [AuthContext.jsx](file:///d:/HTTT18B/KLTN/NovaCare_v2/frontend/src/context/AuthContext.jsx) lưu trữ trạng thái người dùng đăng nhập trong Context và đồng bộ vào LocalStorage. Khi đăng nhập thành công, tự động gọi API `/me` để lấy thông tin thực và gán quyền. Hàm `logout()` xóa sạch bộ nhớ đệm và token y tế để đảm bảo an toàn.
*   **Menu & Định Tuyến Phân Quyền (RBAC)**:
    *   **Sidebar**: Chỉ hiển thị menu tương ứng với vai trò của tài khoản:
        *   `ADMIN`: Xem tất cả (Tổng quan, Bệnh nhân, Lịch hẹn, Quản trị hệ thống).
        *   `DOCTOR`: Xem Tổng quan, Bệnh nhân, Lịch hẹn.
        *   `PATIENT`: Chỉ xem Hồ sơ sức khỏe cá nhân và danh sách Lịch hẹn.
    *   **Bảo vệ URL (ProtectedRoute)**: Chặn đứng truy cập thủ công thông qua gõ địa chỉ trên trình duyệt. Người dùng không có quyền tương ứng truy cập sẽ hiển thị màn hình báo lỗi `403 Forbidden` của Ant Design vô cùng chuyên nghiệp.
*   **Thông Tin Cá Nhân Dropdown & Badge**:
    *   Tại Header, Dropdown avatar hiển thị tên người dùng kèm **Role Badge** có màu sắc phân biệt trực quan: `ADMIN` (Badge Đỏ), `DOCTOR` (Badge Xanh Dương), `PATIENT` (Badge Lục).
    *   **ProfileModal**: Thiết kế Glassmorphism tuyệt đẹp dạng Card hiển thị toàn bộ chi tiết tài khoản: Email, Tên tài khoản, Ngày tham gia hệ thống và trạng thái hoạt động thực của người dùng.
*   **Trang Quản Trị Nhân Sự (StaffManagement)**:
    *   Tuyến đường `/admin/settings` (chỉ hiển thị cho `ADMIN`). Cho phép điền Form tạo mới nhân sự y tế bao gồm các trường thông tin hành chính, số chứng chỉ hành nghề, khoa phòng và mã phòng phân công thực tế của bác sĩ.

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

Dưới đây là kế hoạch chi tiết cần tiếp tục phát triển ngay trong các phiên làm việc tiếp theo để hoàn thiện hệ thống NovaCare HIS:

#### Bước A: Hoàn Thiện Hồ Sơ Bệnh Nhân (Patient Setup Workflow)
*   **Mục tiêu**: Bệnh nhân sau khi tự đăng ký tài khoản online (đang có trạng thái `PENDING_SETUP`) có thể tự bổ sung thông tin CCCD, BHYT, giới tính, ngày sinh thực để chuyển trạng thái sang `ACTIVE`.
*   **Phần việc Backend**:
    *   Viết API `PUT /api/v1/patients/profile/setup` cho phép cập nhật thông tin cá nhân.
    *   Logic kiểm tra chống trùng lặp CCCD/BHYT tương tự như luồng đăng ký tại quầy. Nếu thông tin hợp lệ, cập nhật trạng thái hồ sơ sang `ACTIVE`.
*   **Phần việc Frontend**:
    *   Xây dựng màn hình hoàn thiện hồ sơ y tế dành riêng cho bệnh nhân khi họ đăng nhập mà tài khoản vẫn ở trạng thái `PENDING_SETUP`. Dùng modal hoặc trang riêng để hướng dẫn họ điền thông tin CCCD/BHYT.

#### Bước B: Trang Quản Lý Danh Sách Nhân Sự Y Tế (Staff Directory)
*   **Mục tiêu**: Cung cấp giao diện cho Admin để hiển thị, chỉnh sửa thông tin hoặc đình chỉ hoạt động của nhân sự y tế.
*   **Phần việc Backend**:
    *   Viết API `GET /api/v1/admin/staff` để lấy danh sách nhân viên y tế kèm phân trang và bộ lọc theo Khoa (Department), Tên, hoặc Trạng thái hoạt động.
*   **Phần việc Frontend**:
    *   Thiết kế bảng danh sách nhân viên y tế tại `/admin/settings` (bên cạnh Form tạo mới). Thêm các nút thao tác nhanh (Chỉnh sửa chuyên khoa, Vô hiệu hóa tài khoản).

#### Bước C: Triển Khai Phân Hệ Quản Lý Lịch Hẹn (Appointment-Service)
*   **Mục tiêu**: Cho phép bệnh nhân đặt lịch hẹn khám bệnh trực tuyến với bác sĩ theo khung giờ phòng khám.
*   **Phần việc cần làm**:
    *   Khởi tạo microservice mới `appointment-service` kết nối với database `his_appointment_db`.
    *   Định nghĩa Entity `Appointment` chứa: `id` (Long), `patientId` (Long), `doctorId` (Long), `appointmentDate` (LocalDate), `timeSlot` (String), `status` (Enum: `SCHEDULED`, `CONFIRMED`, `COMPLETED`, `CANCELLED`), `symptoms` (String).
    *   Tích hợp OpenFeign để `appointment-service` gọi sang `identity-service` truy vấn thông tin bác sĩ (`StaffProfile`) và gọi sang `patient-service` truy vấn hồ sơ bệnh nhân (`Patient`).
    *   Viết API đặt lịch khám cho bệnh nhân trên Frontend và giao diện duyệt lịch khám cho bộ phận tiếp đón bệnh viện.
