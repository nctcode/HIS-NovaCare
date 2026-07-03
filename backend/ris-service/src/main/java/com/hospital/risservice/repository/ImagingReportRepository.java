package com.hospital.risservice.repository;

import com.hospital.risservice.domain.ImagingReport;
import com.hospital.risservice.domain.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImagingReportRepository extends JpaRepository<ImagingReport, Long> {
    Optional<ImagingReport> findByImagingOrderId(Long imagingOrderId);
    List<ImagingReport> findByRadiologistIdAndReportStatus(Long radiologistId, ReportStatus reportStatus);
}
