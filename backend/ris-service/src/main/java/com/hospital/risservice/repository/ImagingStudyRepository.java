package com.hospital.risservice.repository;

import com.hospital.risservice.domain.ImagingStudy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ImagingStudyRepository extends JpaRepository<ImagingStudy, Long> {
    Optional<ImagingStudy> findByImagingOrderId(Long imagingOrderId);
    Optional<ImagingStudy> findByStudyUid(String studyUid);
}
