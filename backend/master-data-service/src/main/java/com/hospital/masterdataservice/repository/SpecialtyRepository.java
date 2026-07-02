package com.hospital.masterdataservice.repository;

import com.hospital.masterdataservice.domain.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {
    Optional<Specialty> findByCode(String code);
    List<Specialty> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);
}
