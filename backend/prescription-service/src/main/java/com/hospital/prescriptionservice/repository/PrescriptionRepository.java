package com.hospital.prescriptionservice.repository;

import com.hospital.prescriptionservice.domain.Prescription;
import com.hospital.prescriptionservice.domain.PrescriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    List<Prescription> findByEncounterId(Long encounterId);

    List<Prescription> findByPatientId(Long patientId);

    List<Prescription> findByDoctorId(Long doctorId);

    List<Prescription> findByStatus(PrescriptionStatus status);

    long countByIssuedAtBetween(LocalDateTime start, LocalDateTime end);
}
