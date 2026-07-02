package com.hospital.masterdataservice.repository;

import com.hospital.masterdataservice.domain.Icd10Code;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface Icd10CodeRepository extends JpaRepository<Icd10Code, Long> {
    Optional<Icd10Code> findByCode(String code);
    List<Icd10Code> findByDescriptionContainingIgnoreCaseOrCodeContainingIgnoreCase(String description, String code);
}
