package com.hospital.risservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "imaging_studies")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingStudy extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "imaging_order_id", nullable = false)
    private Long imagingOrderId;

    @Column(name = "study_uid", unique = true, nullable = false)
    private String studyUid;

    @Column(name = "study_date")
    private LocalDateTime studyDate;

    @Column(name = "study_description", columnDefinition = "TEXT")
    private String studyDescription;

    @Column(name = "series_count")
    private Integer seriesCount;

    @Column(name = "image_count")
    private Integer imageCount;

    @Column(name = "dicom_path", length = 500)
    private String dicomPath;

    @Column(name = "pacs_uid")
    private String pacsUid;

    @Column(name = "storage_size")
    private Long storageSize;
}
