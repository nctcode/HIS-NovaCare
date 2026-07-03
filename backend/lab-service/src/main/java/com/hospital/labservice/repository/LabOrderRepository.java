package com.hospital.labservice.repository;

import com.hospital.labservice.domain.LabOrder;
import com.hospital.labservice.domain.LabOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface LabOrderRepository extends JpaRepository<LabOrder, Long> {

    Optional<LabOrder> findByOrderCode(String orderCode);

    List<LabOrder> findByEncounterId(Long encounterId);

    List<LabOrder> findByPatientIdOrderByOrderedAtDesc(Long patientId);

    List<LabOrder> findByStatusOrderByOrderedAtDesc(LabOrderStatus status);

    @Query("SELECT o FROM LabOrder o WHERE " +
           "(:patientId IS NULL OR o.patientId = :patientId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(cast(:fromDate as timestamp) IS NULL OR o.orderedAt >= :fromDate) AND " +
           "(cast(:toDate as timestamp) IS NULL OR o.orderedAt <= :toDate) " +
           "ORDER BY o.orderedAt DESC")
    List<LabOrder> filterOrders(
            @Param("patientId") Long patientId,
            @Param("status") LabOrderStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    List<LabOrder> findByStatusAndOrderedAtBefore(LabOrderStatus status, LocalDateTime dateTime);

    @Query("SELECT MAX(o.orderCode) FROM LabOrder o WHERE o.orderCode LIKE :prefix")
    String findMaxOrderCode(@Param("prefix") String prefix);
}
