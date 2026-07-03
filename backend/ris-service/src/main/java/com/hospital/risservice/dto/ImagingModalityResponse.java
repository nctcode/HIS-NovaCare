package com.hospital.risservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingModalityResponse {
    private Long id;
    private String modalityCode;
    private String modalityName;
    private String description;
    private Boolean requiresContrast;
    private String preparationInstructions;
    private BigDecimal price;
    private BigDecimal contrastPrice;
    private Boolean active;
}
