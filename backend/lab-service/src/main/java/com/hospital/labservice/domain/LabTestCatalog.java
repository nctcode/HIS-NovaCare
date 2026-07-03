package com.hospital.labservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lab_test_catalogs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class LabTestCatalog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_code", unique = true, nullable = false, length = 50)
    private String testCode;

    @Column(name = "test_name", nullable = false)
    private String testName;

    @Column(name = "category", length = 100)
    private String category;

    @Column(name = "sample_type", length = 50)
    private String sampleType;

    @Column(name = "unit", length = 50)
    private String unit;

    @Column(name = "reference_range", length = 100)
    private String referenceRange; // e.g. "70-100" or "< 5.0"

    @Column(name = "price", precision = 18, scale = 2)
    private BigDecimal price;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;
}
