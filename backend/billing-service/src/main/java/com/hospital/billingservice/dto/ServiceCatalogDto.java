package com.hospital.billingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCatalogDto {
    private Long id;
    private String serviceCode;
    private String serviceName;
    private BigDecimal price;
    private Boolean active;
}
