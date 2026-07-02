package com.hospital.pharmacyservice.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseResponse {
    private Long dispenseRecordId;
    private Long prescriptionId;
    private String prescriptionNo;
    private String patientName;
    private String pharmacistName;
    private LocalDateTime dispenseDate;
    private String notes;
    private List<DispenseItemResponse> items;
}
