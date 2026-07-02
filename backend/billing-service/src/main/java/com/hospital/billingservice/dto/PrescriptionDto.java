package com.hospital.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionDto {
    private Long id;
    private String prescriptionNo;
    private Long encounterId;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String status;
    private LocalDateTime issuedAt;
    private String notes;
    private List<PrescriptionItemDto> items;
    private BigDecimal totalAmount;
}
