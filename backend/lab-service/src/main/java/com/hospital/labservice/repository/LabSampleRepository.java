package com.hospital.labservice.repository;

import com.hospital.labservice.domain.LabSample;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LabSampleRepository extends JpaRepository<LabSample, Long> {

    Optional<LabSample> findByLabOrderId(Long labOrderId);

    Optional<LabSample> findBySampleId(String sampleId);
}
