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
public class ImagingOrderResponse {
    private Long id;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String modalityCode;
    private String modalityName;
    private String bodyPart;
    private String clinicalIndication;
    private String priority;
    private String status;
    private LocalDateTime orderedAt;
    private LocalDateTime scheduledAt;
    private LocalDateTime performedAt;
    private LocalDateTime completedAt;
    private String notes;

    // Associated structures
    private ImagingStudyResponse study;
    private ImagingReportResponse report;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ImagingStudyResponse {
        private Long id;
        private String studyUid;
        private LocalDateTime studyDate;
        private String studyDescription;
        private Integer seriesCount;
        private Integer imageCount;
        private String dicomPath;
        private String pacsUid;
        private Long storageSize;
    }
}
