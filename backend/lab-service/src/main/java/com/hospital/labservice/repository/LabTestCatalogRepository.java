package com.hospital.labservice.repository;

import com.hospital.labservice.domain.LabTestCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabTestCatalogRepository extends JpaRepository<LabTestCatalog, Long> {

    Optional<LabTestCatalog> findByTestCode(String testCode);

    Optional<LabTestCatalog> findByTestCodeAndActiveTrue(String testCode);

    List<LabTestCatalog> findAllByActiveTrue();

    List<LabTestCatalog> findByCategoryContainingIgnoreCaseOrTestNameContainingIgnoreCase(String category, String testName);
}
