package com.hospital.labservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabOrderResponse {
    private Long id;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private String patientName;
    private String patientPhone;
    private Long doctorId;
    private String doctorName;
    private String testCode;
    private String testName;
    private String sampleType;
    private String priority;
    private String status;
    private LocalDateTime orderedAt;
    private LocalDateTime collectedAt;
    private LocalDateTime receivedAt;
    private LocalDateTime completedAt;
    private String notes;
    
    // Result
    private LabResultResponse result;
    
    // Sample ID (if collected)
    private String sampleId;
    private String containerType;
}
