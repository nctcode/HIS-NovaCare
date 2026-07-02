package com.hospital.pharmacyservice.repository;

import com.hospital.pharmacyservice.domain.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    Optional<Medicine> findByMedicineCode(String code);
    List<Medicine> findByActiveTrue();
    List<Medicine> findByMedicineNameContainingIgnoreCaseOrMedicineCodeContainingIgnoreCase(String name, String code);
}
