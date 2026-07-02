package com.hospital.emrservice.repository;

import com.hospital.emrservice.domain.VitalSigns;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VitalSignsRepository extends JpaRepository<VitalSigns, Long> {

    List<VitalSigns> findByEncounterIdOrderByTakenAtDesc(Long encounterId);
}
