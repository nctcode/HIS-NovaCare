package com.hospital.risservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingReportResponse {
    private Long id;
    private Long imagingOrderId;
    private Long radiologistId;
    private String radiologistName;
    private String reportContent;
    private String findings;
    private String impression;
    private String recommendations;
    private Boolean isUrgent;
    private String reportStatus;
    private LocalDateTime validatedAt;
}
