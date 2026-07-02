package com.hospital.patientservice.repository;

import com.hospital.patientservice.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByCccd(String cccd);
    Optional<Patient> findByBhyt(String bhyt);
    Optional<Patient> findByUserAccountId(String userAccountId);
    Optional<Patient> findByPhone(String phone);

    long countByPatientCodeStartingWith(String prefix);

    @Query("SELECT p FROM Patient p WHERE " +
           "LOWER(p.cccd) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.phone) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.patientCode) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.fullName) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Patient> searchPatients(@Param("query") String query);
}

