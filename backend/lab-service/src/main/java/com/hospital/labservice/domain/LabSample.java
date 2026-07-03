package com.hospital.labservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lab_samples", indexes = {
        @Index(name = "idx_lab_samples_order", columnList = "lab_order_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class LabSample extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lab_order_id", nullable = false)
    private Long labOrderId;

    @Column(name = "sample_id", unique = true, nullable = false, length = 50)
    private String sampleId;

    @Column(name = "sample_type", length = 50)
    private String sampleType;

    @Column(name = "collection_date")
    private LocalDateTime collectionDate;

    @Column(name = "collected_by")
    private Long collectedBy; // Technician Profile ID

    @Column(name = "container_type", length = 50)
    private String containerType;

    @Column(name = "quantity", length = 50)
    private String quantity;

    @Column(name = "storage_location", length = 100)
    private String storageLocation;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}
