package com.hospital.masterdataservice.repository;

import com.hospital.masterdataservice.domain.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    Optional<Medicine> findByCode(String code);

    List<Medicine> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);

    List<Medicine> findByActiveTrue();
}
