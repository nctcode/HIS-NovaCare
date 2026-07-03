package com.hospital.labservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lab_results", indexes = {
        @Index(name = "idx_lab_results_order", columnList = "lab_order_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class LabResult extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lab_order_id", nullable = false)
    private Long labOrderId;

    @Column(name = "test_code", nullable = false, length = 50)
    private String testCode;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(name = "result_value")
    private String resultValue;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "reference_range", length = 100)
    private String referenceRange;

    @Builder.Default
    @Column(name = "is_abnormal", nullable = false)
    private Boolean isAbnormal = false;

    @Column(name = "abnormal_flag", length = 10) // HIGH, LOW, CRITICAL
    private String abnormalFlag;

    @Column(name = "interpreted_text", columnDefinition = "TEXT")
    private String interpretedText;

    @Column(name = "validated_by")
    private Long validatedBy; // Lab Tech Profile ID

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;
}
