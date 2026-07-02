package com.hospital.pharmacyservice.repository;

import com.hospital.pharmacyservice.domain.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {

    List<InventoryBatch> findByMedicineIdAndActiveTrueAndRemainingQuantityGreaterThanAndExpiryDateGreaterThanEqualOrderByExpiryDateAsc(
            Long medicineId, Integer minQty, LocalDate today);

    List<InventoryBatch> findByExpiryDateLessThanAndRemainingQuantityGreaterThanAndActiveTrue(
            LocalDate date, Integer minQty);

    List<InventoryBatch> findByExpiryDateBetweenAndRemainingQuantityGreaterThanAndActiveTrue(
            LocalDate start, LocalDate end, Integer minQty);

    @Query("SELECT b.medicine.id, SUM(b.remainingQuantity) FROM InventoryBatch b " +
           "WHERE b.active = true AND b.expiryDate >= :today " +
           "GROUP BY b.medicine.id")
    List<Object[]> getMedicineStocks(@Param("today") LocalDate today);

    List<InventoryBatch> findByMedicineIdAndRemainingQuantityGreaterThanAndActiveTrue(Long medicineId, Integer minQty);
}
