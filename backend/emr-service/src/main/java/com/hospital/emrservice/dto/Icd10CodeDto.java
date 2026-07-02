package com.hospital.emrservice.dto;

import lombok.Data;

@Data
public class Icd10CodeDto {
    private Long id;
    private String code;
    private String description;
}
