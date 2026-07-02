package com.hospital.identityservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * Hồ sơ chuyên môn của Nhân viên Y tế (Bác sĩ, Y tá...).
 * Liên kết 1-1 với UserAccount (khi UserAccount có Role là DOCTOR/NURSE).
 * Dùng làm bridge đến doctor-service trong tương lai nếu cần tách service.
 */
@Entity
@Table(name = "staff_profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Liên kết 1-1 với UserAccount */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_account_id", nullable = false, unique = true)
    private UserAccount userAccount;

    /** Họ tên đầy đủ */
    @Column(nullable = false)
    private String fullName;

    /** Số chứng chỉ hành nghề (Practitioner License) */
    @Column(name = "practitioner_license", unique = true)
    private String practitionerLicense;

    /** Chuyên khoa (VD: "Nội khoa", "Ngoại khoa", "Tim mạch"...) */
    private String department;

    /** Mã phòng khám được phân công */
    private String roomId;

    /** Số điện thoại liên hệ nội bộ */
    private String phone;

    private LocalDate dateOfBirth;

    /** Ngày bắt đầu làm việc tại bệnh viện */
    private LocalDate startDate;

    @Column(name = "is_active")
    @Builder.Default
    private boolean active = true;
}
