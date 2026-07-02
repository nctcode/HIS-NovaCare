package com.hospital.billingservice.repository;

import com.hospital.billingservice.domain.DepositStatus;
import com.hospital.billingservice.domain.PatientDeposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PatientDepositRepository extends JpaRepository<PatientDeposit, Long> {
    List<PatientDeposit> findByPatientIdOrderByDepositDateDesc(Long patientId);
    List<PatientDeposit> findByPatientIdAndStatus(Long patientId, DepositStatus status);
    List<PatientDeposit> findByEncounterId(Long encounterId);
}
