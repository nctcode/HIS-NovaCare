package com.hospital.billingservice.repository;

import com.hospital.billingservice.domain.Invoice;
import com.hospital.billingservice.domain.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNo(String invoiceNo);

    Optional<Invoice> findByEncounterId(Long encounterId);

    List<Invoice> findByPatientIdOrderByIssuedDateDesc(Long patientId);

    List<Invoice> findByStatus(InvoiceStatus status);

    List<Invoice> findByStatusAndDueDateBefore(InvoiceStatus status, LocalDate today);

    @Query("SELECT i FROM Invoice i WHERE " +
           "(:patientId IS NULL OR i.patientId = :patientId) AND " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(cast(:fromDate as timestamp) IS NULL OR i.issuedDate >= :fromDate) AND " +
           "(cast(:toDate as timestamp) IS NULL OR i.issuedDate <= :toDate) " +
           "ORDER BY i.issuedDate DESC")
    List<Invoice> filterInvoices(
            @Param("patientId") Long patientId,
            @Param("status") InvoiceStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    @Query("SELECT MAX(i.invoiceNo) FROM Invoice i WHERE i.invoiceNo LIKE :prefix")
    String findMaxInvoiceNo(@Param("prefix") String prefix);
}
