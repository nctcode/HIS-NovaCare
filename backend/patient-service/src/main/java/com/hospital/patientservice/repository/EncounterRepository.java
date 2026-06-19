package com.hospital.patientservice.repository;

import com.hospital.patientservice.domain.Encounter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EncounterRepository extends JpaRepository<Encounter, Long> {
    List<Encounter> findByPatientIdOrderByEncounterTimeDesc(Long patientId);
}
