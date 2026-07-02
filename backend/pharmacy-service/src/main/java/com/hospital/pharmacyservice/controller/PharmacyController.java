package com.hospital.pharmacyservice.controller;

import com.hospital.pharmacyservice.dto.*;
import com.hospital.pharmacyservice.service.DispenseService;
import com.hospital.pharmacyservice.service.InventoryBatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pharmacy")
@RequiredArgsConstructor
public class PharmacyController {

    private final DispenseService dispenseService;
    private final InventoryBatchService inventoryBatchService;

    @PostMapping("/dispense")
    @PreAuthorize("hasRole('PHARMACIST')")
    public ResponseEntity<DispenseResponse> dispensePrescription(@Valid @RequestBody DispenseRequest request) {
        return ResponseEntity.ok(dispenseService.dispensePrescription(request));
    }

    @GetMapping("/dispense/prescription/{prescriptionId}")
    @PreAuthorize("hasAnyRole('PHARMACIST','DOCTOR','ADMIN')")
    public ResponseEntity<List<DispenseResponse>> getDispenseHistory(@PathVariable Long prescriptionId) {
        return ResponseEntity.ok(dispenseService.getDispenseHistory(prescriptionId));
    }

    @GetMapping("/inventory/medicine/{medicineId}")
    @PreAuthorize("hasAnyRole('PHARMACIST','ADMIN')")
    public ResponseEntity<List<InventoryBatchResponse>> getBatchesByMedicine(@PathVariable Long medicineId) {
        return ResponseEntity.ok(inventoryBatchService.getBatchesByMedicine(medicineId));
    }

    @GetMapping("/inventory/low-stock")
    @PreAuthorize("hasAnyRole('PHARMACIST','ADMIN')")
    public ResponseEntity<List<MedicineInventoryResponse>> getLowStockMedicines(
            @RequestParam(defaultValue = "50") int threshold) {
        return ResponseEntity.ok(inventoryBatchService.getLowStockMedicines(threshold));
    }

    @GetMapping("/inventory/expiring")
    @PreAuthorize("hasAnyRole('PHARMACIST','ADMIN')")
    public ResponseEntity<List<InventoryBatchResponse>> getExpiringBatches(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(inventoryBatchService.getExpiringBatches(days));
    }

    @PostMapping("/inventory/receive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InventoryBatchResponse> receiveBatch(@Valid @RequestBody BatchReceivingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryBatchService.receiveBatch(request));
    }

    @GetMapping("/medicines")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MedicineInventoryResponse>> getAllMedicines() {
        return ResponseEntity.ok(inventoryBatchService.getAllInventory());
    }
}
