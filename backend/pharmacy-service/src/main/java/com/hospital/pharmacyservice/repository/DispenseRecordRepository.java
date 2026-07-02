package com.hospital.pharmacyservice.repository;

import com.hospital.pharmacyservice.domain.DispenseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DispenseRecordRepository extends JpaRepository<DispenseRecord, Long> {
    Optional<DispenseRecord> findByPrescriptionId(Long prescriptionId);
    List<DispenseRecord> findByPharmacistId(Long pharmacistId);
    List<DispenseRecord> findByDispenseDateBetween(LocalDateTime start, LocalDateTime end);
}
