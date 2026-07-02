package com.hospital.pharmacyservice.repository;

import com.hospital.pharmacyservice.domain.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByMedicineId(Long medicineId);
    List<InventoryTransaction> findByBatchId(Long batchId);
    List<InventoryTransaction> findByTransactionDateBetween(LocalDateTime start, LocalDateTime end);
}
