package com.hospital.pharmacyservice.repository;

import com.hospital.pharmacyservice.domain.DispenseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DispenseItemRepository extends JpaRepository<DispenseItem, Long> {
    List<DispenseItem> findByDispenseRecordId(Long dispenseRecordId);
    List<DispenseItem> findByPrescriptionItemId(Long prescriptionItemId);
}
