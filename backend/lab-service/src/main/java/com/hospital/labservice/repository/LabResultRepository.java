package com.hospital.labservice.repository;

import com.hospital.labservice.domain.LabResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    Optional<LabResult> findByLabOrderId(Long labOrderId);

    List<LabResult> findAllByLabOrderId(Long labOrderId);
}
