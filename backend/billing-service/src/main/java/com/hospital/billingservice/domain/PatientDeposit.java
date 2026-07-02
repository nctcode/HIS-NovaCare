package com.hospital.billingservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "patient_deposits", indexes = {
        @Index(name = "idx_deposits_patient", columnList = "patient_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PatientDeposit extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "encounter_id")
    private Long encounterId;

    @Column(name = "deposit_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal depositAmount;

    @Builder.Default
    @Column(name = "deposit_date", nullable = false)
    private LocalDateTime depositDate = LocalDateTime.now();

    @Builder.Default
    @Column(name = "used_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal usedAmount = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "refunded_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal refundedAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private DepositStatus status = DepositStatus.ACTIVE;
}
