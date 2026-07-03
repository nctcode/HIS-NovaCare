package com.hospital.risservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "imaging_modalities")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingModality extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "modality_code", unique = true, nullable = false, length = 30)
    private String modalityCode;

    @Column(name = "modality_name", nullable = false)
    private String modalityName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "requires_contrast")
    private Boolean requiresContrast = false;

    @Column(name = "preparation_instructions", columnDefinition = "TEXT")
    private String preparationInstructions;

    @Column(name = "price", nullable = false)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(name = "contrast_price")
    private BigDecimal contrastPrice = BigDecimal.ZERO;

    private Boolean active = true;
}
