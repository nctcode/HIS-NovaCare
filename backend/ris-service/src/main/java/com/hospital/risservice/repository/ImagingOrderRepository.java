package com.hospital.risservice.repository;

import com.hospital.risservice.domain.ImagingOrder;
import com.hospital.risservice.domain.ImagingOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ImagingOrderRepository extends JpaRepository<ImagingOrder, Long> {

    Optional<ImagingOrder> findByOrderCode(String orderCode);

    List<ImagingOrder> findByEncounterId(Long encounterId);

    List<ImagingOrder> findByPatientIdOrderByOrderedAtDesc(Long patientId);

    List<ImagingOrder> findByStatusOrderByOrderedAtDesc(ImagingOrderStatus status);

    @Query("SELECT o FROM ImagingOrder o WHERE " +
           "(:patientId IS NULL OR o.patientId = :patientId) AND " +
           "(:status IS NULL OR o.status = :status) AND " +
           "(cast(:fromDate as timestamp) IS NULL OR o.orderedAt >= :fromDate) AND " +
           "(cast(:toDate as timestamp) IS NULL OR o.orderedAt <= :toDate) " +
           "ORDER BY o.orderedAt DESC")
    List<ImagingOrder> filterOrders(
            @Param("patientId") Long patientId,
            @Param("status") ImagingOrderStatus status,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate
    );

    List<ImagingOrder> findByStatusAndOrderedAtBefore(ImagingOrderStatus status, LocalDateTime dateTime);

    @Query("SELECT MAX(o.orderCode) FROM ImagingOrder o WHERE o.orderCode LIKE :prefix")
    String findMaxOrderCode(@Param("prefix") String prefix);
}
