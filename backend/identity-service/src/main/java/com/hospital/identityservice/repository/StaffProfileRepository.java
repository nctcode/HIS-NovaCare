package com.hospital.identityservice.repository;

import com.hospital.identityservice.domain.StaffProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long> {
    Optional<StaffProfile> findByUserAccountId(UUID userAccountId);
    boolean existsByPractitionerLicense(String license);

    @Query("SELECT sp FROM StaffProfile sp JOIN sp.userAccount ua JOIN ua.roles r WHERE r = 'DOCTOR' AND sp.active = true")
    List<StaffProfile> findAllDoctors();
}

