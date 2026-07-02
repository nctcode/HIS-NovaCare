package com.hospital.pharmacyservice.service;

import com.hospital.pharmacyservice.client.IdentityServiceClient;
import com.hospital.pharmacyservice.client.PrescriptionServiceClient;
import com.hospital.pharmacyservice.config.RabbitMQConfig;
import com.hospital.pharmacyservice.domain.*;
import com.hospital.pharmacyservice.dto.*;
import com.hospital.pharmacyservice.event.PrescriptionDispensedEvent;
import com.hospital.pharmacyservice.exception.*;
import com.hospital.pharmacyservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DispenseService {

    private final DispenseRecordRepository dispenseRecordRepository;
    private final InventoryBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final PrescriptionServiceClient prescriptionClient;
    private final IdentityServiceClient identityClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public DispenseResponse dispensePrescription(DispenseRequest request) {
        log.info("Processing dispense request for prescription ID: {} by pharmacist ID: {}",
                request.getPrescriptionId(), request.getPharmacistId());

        // 1. Verify Prescription status
        PrescriptionResponse prescription;
        try {
            prescription = prescriptionClient.getById(request.getPrescriptionId());
        } catch (Exception e) {
            throw new PrescriptionNotFoundException("Không tìm thấy đơn thuốc hoặc lỗi kết nối: " + e.getMessage());
        }

        if (prescription == null) {
            throw new PrescriptionNotFoundException("Đơn thuốc không tồn tại trên hệ thống");
        }

        if (!"PENDING".equalsIgnoreCase(prescription.getStatus())) {
            throw new InvalidDispenseStatusException("Chỉ có thể cấp phát đơn thuốc đang ở trạng thái PENDING");
        }

        // 2. Verify Pharmacist existence
        StaffSummaryDto pharmacist;
        try {
            pharmacist = identityClient.getStaffSummary(request.getPharmacistId());
        } catch (Exception e) {
            throw new PharmacistNotFoundException("Không tìm thấy thông tin dược sĩ cấp phát: " + e.getMessage());
        }

        if (pharmacist == null) {
            throw new PharmacistNotFoundException("Dược sĩ cấp phát không hợp lệ");
        }

        // Create dispense record
        DispenseRecord record = DispenseRecord.builder()
                .prescriptionId(request.getPrescriptionId())
                .pharmacistId(request.getPharmacistId())
                .dispenseDate(LocalDateTime.now())
                .notes(request.getNotes())
                .build();

        BigDecimal totalDispensedAmount = BigDecimal.ZERO;
        List<DispenseItemResponse> itemResponses = new ArrayList<>();

        // 3. Process each item and deduct inventory
        for (DispenseItemRequest itemReq : request.getItems()) {
            InventoryBatch batch = batchRepository.findById(itemReq.getBatchId())
                    .orElseThrow(() -> new PrescriptionNotFoundException("Không tìm thấy lô hàng với ID: " + itemReq.getBatchId()));

            if (!batch.isActive()) {
                throw new BatchExpiredException("Lô hàng với ID " + itemReq.getBatchId() + " hiện không hoạt động");
            }

            if (batch.getRemainingQuantity() < itemReq.getQuantityDispensed()) {
                throw new InsufficientStockException("Số lượng tồn kho trong lô không đủ để cấp phát thuốc " +
                        batch.getMedicine().getMedicineName() + ". Còn lại: " + batch.getRemainingQuantity());
            }

            // Deduct stock
            batch.setRemainingQuantity(batch.getRemainingQuantity() - itemReq.getQuantityDispensed());
            batchRepository.save(batch);

            // Record dispense item
            DispenseItem item = DispenseItem.builder()
                    .prescriptionItemId(itemReq.getPrescriptionItemId())
                    .medicine(batch.getMedicine())
                    .batch(batch)
                    .quantityDispensed(itemReq.getQuantityDispensed())
                    .unitPriceAtDispense(batch.getMedicine().getUnitPrice())
                    .build();

            record.addItem(item);

            BigDecimal amount = batch.getMedicine().getUnitPrice().multiply(BigDecimal.valueOf(itemReq.getQuantityDispensed()));
            totalDispensedAmount = totalDispensedAmount.add(amount);

            // Record transaction
            InventoryTransaction transaction = InventoryTransaction.builder()
                    .medicine(batch.getMedicine())
                    .batch(batch)
                    .transactionType(TransactionType.DISPENSED)
                    .quantityChange(-itemReq.getQuantityDispensed())
                    .referenceId(request.getPrescriptionId())
                    .referenceType("PRESCRIPTION")
                    .performedBy(pharmacist.getUsername())
                    .notes("Cấp phát thuốc theo đơn số: " + prescription.getPrescriptionNo())
                    .build();

            transactionRepository.save(transaction);

            itemResponses.add(DispenseItemResponse.builder()
                    .prescriptionItemId(itemReq.getPrescriptionItemId())
                    .medicineId(batch.getMedicine().getId())
                    .medicineName(batch.getMedicine().getMedicineName())
                    .unit(batch.getMedicine().getUnit())
                    .batchNo(batch.getBatchNo())
                    .quantityDispensed(itemReq.getQuantityDispensed())
                    .unitPriceAtDispense(batch.getMedicine().getUnitPrice())
                    .amount(amount)
                    .build());
        }

        DispenseRecord savedRecord = dispenseRecordRepository.save(record);

        // 4. Update Prescription status to DISPENSED in prescription-service
        try {
            prescriptionClient.updateStatus(request.getPrescriptionId(), "DISPENSED");
        } catch (Exception e) {
            log.error("Failed to update prescription status to DISPENSED for ID: {}, err: {}",
                    request.getPrescriptionId(), e.getMessage());
        }

        // 5. Publish PrescriptionDispensedEvent to RabbitMQ (billing.exchange)
        PrescriptionDispensedEvent dispensedEvent = PrescriptionDispensedEvent.builder()
                .prescriptionId(request.getPrescriptionId())
                .dispenseRecordId(savedRecord.getId())
                .patientId(prescription.getPatientId())
                .pharmacistId(request.getPharmacistId())
                .totalAmount(totalDispensedAmount)
                .notes(request.getNotes())
                .dispensedAt(savedRecord.getDispenseDate())
                .build();

        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.BILLING_EXCHANGE,
                    RabbitMQConfig.PRESCRIPTION_DISPENSED_ROUTING_KEY,
                    dispensedEvent
            );
            log.info("Published PrescriptionDispensedEvent to RabbitMQ for: {}", prescription.getPrescriptionNo());
        } catch (Exception e) {
            log.error("Failed to publish PrescriptionDispensedEvent to RabbitMQ: {}", e.getMessage());
        }

        if (savedRecord.getItems() != null && savedRecord.getItems().size() == itemResponses.size()) {
            for (int i = 0; i < itemResponses.size(); i++) {
                itemResponses.get(i).setId(savedRecord.getItems().get(i).getId());
            }
        }

        return DispenseResponse.builder()
                .dispenseRecordId(savedRecord.getId())
                .prescriptionId(request.getPrescriptionId())
                .prescriptionNo(prescription.getPrescriptionNo())
                .patientName(prescription.getPatientName())
                .pharmacistName(pharmacist.getFullName())
                .dispenseDate(savedRecord.getDispenseDate())
                .notes(savedRecord.getNotes())
                .items(itemResponses)
                .build();
    }

    @Transactional(readOnly = true)
    public List<DispenseResponse> getDispenseHistory(Long prescriptionId) {
        List<DispenseRecord> list = dispenseRecordRepository.findByPrescriptionId(prescriptionId)
                .stream().collect(Collectors.toList());

        String pharmacistName = "N/A";
        return list.stream().map(r -> {
            String pName = pharmacistName;
            try {
                StaffSummaryDto staff = identityClient.getStaffSummary(r.getPharmacistId());
                if (staff != null) pName = staff.getFullName();
            } catch (Exception e) {
                log.warn("Failed to fetch pharmacist details via Feign: {}", e.getMessage());
            }

            List<DispenseItemResponse> itemResponses = r.getItems().stream()
                    .map(item -> DispenseItemResponse.builder()
                            .id(item.getId())
                            .prescriptionItemId(item.getPrescriptionItemId())
                            .medicineId(item.getMedicine().getId())
                            .medicineName(item.getMedicine().getMedicineName())
                            .unit(item.getMedicine().getUnit())
                            .batchNo(item.getBatch().getBatchNo())
                            .quantityDispensed(item.getQuantityDispensed())
                            .unitPriceAtDispense(item.getUnitPriceAtDispense())
                            .amount(item.getUnitPriceAtDispense().multiply(BigDecimal.valueOf(item.getQuantityDispensed())))
                            .build())
                    .collect(Collectors.toList());

            return DispenseResponse.builder()
                    .dispenseRecordId(r.getId())
                    .prescriptionId(r.getPrescriptionId())
                    .pharmacistName(pName)
                    .dispenseDate(r.getDispenseDate())
                    .notes(r.getNotes())
                    .items(itemResponses)
                    .build();
        }).collect(Collectors.toList());
    }
}
