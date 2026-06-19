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
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Optional: map to identity-service user account if they created one online
    @Column(name = "user_account_id")
    private Long userAccountId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    private String gender;

    @Column(unique = true)
    private String phone;

    private String email;
    private String address;

    @Column(unique = true, nullable = false)
    private String cccd;

    @Column(unique = true)
    private String bhyt;

    private String bloodType;

    private String emergencyContact;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
