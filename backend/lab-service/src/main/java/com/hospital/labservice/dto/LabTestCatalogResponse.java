package com.hospital.labservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabTestCatalogResponse {
    private Long id;
    private String testCode;
    private String testName;
    private String category;
    private String sampleType;
    private String unit;
    private String referenceRange;
    private BigDecimal price;
    private Boolean active;
}
