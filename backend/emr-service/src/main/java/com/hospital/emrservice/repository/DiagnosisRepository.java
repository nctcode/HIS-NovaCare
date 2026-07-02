package com.hospital.emrservice.repository;

import com.hospital.emrservice.domain.Diagnosis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiagnosisRepository extends JpaRepository<Diagnosis, Long> {

    List<Diagnosis> findByEncounterIdOrderByIsPrimaryDesc(Long encounterId);

    List<Diagnosis> findByEncounterIdAndIsPrimaryTrue(Long encounterId);
}
