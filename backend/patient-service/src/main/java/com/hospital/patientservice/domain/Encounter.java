package com.hospital.patientservice.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "encounters")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Encounter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // Bác sĩ phụ trách (lưu ID từ doctor-service hoặc identity-service)
    private Long doctorId;

    @Column(columnDefinition = "TEXT")
    private String reasonForVisit;

    private String bloodPressure;
    private Integer heartRate;
    private Double temperature;
    private Double weight;

    @Column(columnDefinition = "TEXT")
    private String diagnosis;

    private String icd10Code;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "encounter_time")
    private LocalDateTime encounterTime;

    @PrePersist
    protected void onCreate() {
        if (encounterTime == null) {
            encounterTime = LocalDateTime.now();
        }
    }
}
