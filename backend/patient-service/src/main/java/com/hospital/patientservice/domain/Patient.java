package com.hospital.patientservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    public enum PatientStatus {
        ACTIVE,          // Hồ sơ đầy đủ, hoạt động
        PENDING_SETUP,   // Tạo từ Event (chờ bổ sung CCCD/BHYT)
        INACTIVE         // Tạm ngưng
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Mã bệnh nhân chuẩn HIS: BN-2026-00001 */
    @Column(name = "patient_code", unique = true)
    private String patientCode;

    /** ID tài khoản bên identity-service (nếu bệnh nhân đã đăng ký online) */
    @Column(name = "user_account_id", unique = true)
    private String userAccountId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(nullable = false)
    private PatientStatus status = PatientStatus.ACTIVE;

    private String gender;

    @Column(unique = true)
    private String phone;

    private String email;
    private String address;

    @Column(unique = true)
    private String cccd;

    @Column(unique = true)
    private String bhyt;

    private String bloodType;

    private String emergencyContact;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
