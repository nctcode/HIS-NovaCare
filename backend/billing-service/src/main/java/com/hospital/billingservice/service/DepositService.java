package com.hospital.billingservice.service;

import com.hospital.billingservice.client.PatientServiceClient;
import com.hospital.billingservice.domain.DepositStatus;
import com.hospital.billingservice.domain.PatientDeposit;
import com.hospital.billingservice.dto.DepositRequest;
import com.hospital.billingservice.dto.DepositResponse;
import com.hospital.billingservice.dto.PatientDto;
import com.hospital.billingservice.exception.DepositNotFoundException;
import com.hospital.billingservice.exception.InsufficientDepositException;
import com.hospital.billingservice.repository.PatientDepositRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepositService {

    private final PatientDepositRepository depositRepository;
    private final PatientServiceClient patientServiceClient;

    @Transactional
    public DepositResponse createDeposit(DepositRequest request) {
        // Verify patient exists
        PatientDto patient = patientServiceClient.getPatientById(request.getPatientId());
        
        PatientDeposit deposit = PatientDeposit.builder()
                .patientId(request.getPatientId())
                .encounterId(request.getEncounterId())
                .depositAmount(request.getDepositAmount())
                .usedAmount(BigDecimal.ZERO)
                .refundedAmount(BigDecimal.ZERO)
                .status(DepositStatus.ACTIVE)
                .build();

        PatientDeposit saved = depositRepository.save(deposit);
        return mapToResponse(saved, patient != null ? patient.getFullName() : "Bệnh nhân " + request.getPatientId());
    }

    @Transactional(readOnly = true)
    public List<DepositResponse> getPatientDeposits(Long patientId) {
        String patientName = "Bệnh nhân " + patientId;
        try {
            PatientDto patient = patientServiceClient.getPatientById(patientId);
            if (patient != null) {
                patientName = patient.getFullName();
            }
        } catch (Exception e) {
            log.warn("Could not fetch patient name for ID: {}", patientId);
        }
        
        final String name = patientName;
        return depositRepository.findByPatientIdOrderByDepositDateDesc(patientId).stream()
                .map(d -> mapToResponse(d, name))
                .collect(Collectors.toList());
    }

    @Transactional
    public DepositResponse refundDeposit(Long depositId) {
        PatientDeposit deposit = depositRepository.findById(depositId)
                .orElseThrow(() -> new DepositNotFoundException("Không tìm thấy khoản tạm ứng y tế với ID: " + depositId));

        if (deposit.getStatus() != DepositStatus.ACTIVE) {
            throw new InsufficientDepositException("Khoản tạm ứng này đã được quyết toán hoặc đã hủy");
        }

        BigDecimal remainingAmount = deposit.getDepositAmount().subtract(deposit.getUsedAmount());
        deposit.setRefundedAmount(remainingAmount);
        deposit.setStatus(DepositStatus.REFUNDED);

        PatientDeposit saved = depositRepository.save(deposit);
        
        String patientName = "Bệnh nhân " + deposit.getPatientId();
        try {
            PatientDto patient = patientServiceClient.getPatientById(deposit.getPatientId());
            if (patient != null) {
                patientName = patient.getFullName();
            }
        } catch (Exception e) {
            log.warn("Could not fetch patient name");
        }
        
        return mapToResponse(saved, patientName);
    }

    @Transactional
    public BigDecimal applyDepositForPatient(Long patientId, BigDecimal amountRequired) {
        List<PatientDeposit> activeDeposits = depositRepository.findByPatientIdAndStatus(patientId, DepositStatus.ACTIVE);
        
        BigDecimal amountApplied = BigDecimal.ZERO;
        BigDecimal amountRemainingToPay = amountRequired;

        for (PatientDeposit deposit : activeDeposits) {
            if (amountRemainingToPay.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal depositAvailable = deposit.getDepositAmount()
                    .subtract(deposit.getUsedAmount())
                    .subtract(deposit.getRefundedAmount());

            if (depositAvailable.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal deduction = depositAvailable.min(amountRemainingToPay);
                deposit.setUsedAmount(deposit.getUsedAmount().add(deduction));
                
                if (deposit.getUsedAmount().compareTo(deposit.getDepositAmount()) >= 0) {
                    deposit.setStatus(DepositStatus.USED);
                }

                depositRepository.save(deposit);
                amountApplied = amountApplied.add(deduction);
                amountRemainingToPay = amountRemainingToPay.subtract(deduction);
            }
        }

        return amountApplied;
    }

    private DepositResponse mapToResponse(PatientDeposit deposit, String patientName) {
        return DepositResponse.builder()
                .id(deposit.getId())
                .patientId(deposit.getPatientId())
                .patientName(patientName)
                .encounterId(deposit.getEncounterId())
                .depositAmount(deposit.getDepositAmount())
                .depositDate(deposit.getDepositDate())
                .usedAmount(deposit.getUsedAmount())
                .refundedAmount(deposit.getRefundedAmount())
                .status(deposit.getStatus().name())
                .statusDescription(deposit.getStatus().getDescription())
                .createdBy(deposit.getCreatedBy())
                .build();
    }
}
