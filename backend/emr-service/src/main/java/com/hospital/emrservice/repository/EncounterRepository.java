package com.hospital.emrservice.repository;

import com.hospital.emrservice.domain.Encounter;
import com.hospital.emrservice.domain.EncounterStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface EncounterRepository extends JpaRepository<Encounter, Long> {

    List<Encounter> findByPatientIdOrderByEncounterDateDesc(Long patientId);

    List<Encounter> findByDoctorIdAndEncounterDateBetweenOrderByEncounterDateDesc(
            Long doctorId, LocalDateTime from, LocalDateTime to);

    List<Encounter> findByDoctorIdOrderByEncounterDateDesc(Long doctorId);

    Optional<Encounter> findByAppointmentId(Long appointmentId);

    boolean existsByPatientIdAndDoctorIdAndStatus(Long patientId, Long doctorId, EncounterStatus status);

    List<Encounter> findByStatusAndEncounterDateBefore(EncounterStatus status, LocalDateTime before);

    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(e.encounterNumber, 10, 5) AS int)), 0) " +
           "FROM Encounter e WHERE e.encounterNumber LIKE :prefix%")
    Integer findMaxSequenceForPrefix(@Param("prefix") String prefix);
}
