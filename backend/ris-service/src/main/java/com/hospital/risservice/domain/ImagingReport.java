package com.hospital.risservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "imaging_reports")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingReport extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "imaging_order_id", nullable = false)
    private Long imagingOrderId;

    @Column(name = "radiologist_id", nullable = false)
    private Long radiologistId;

    @Column(name = "report_content", columnDefinition = "TEXT")
    private String reportContent;

    @Column(columnDefinition = "TEXT")
    private String impression;

    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "is_urgent")
    private Boolean isUrgent = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_status", length = 30)
    private ReportStatus reportStatus = ReportStatus.DRAFT;

    @Column(name = "validated_at")
    private LocalDateTime validatedAt;
}
