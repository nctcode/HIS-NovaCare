package com.hospital.billingservice.service;

import com.hospital.billingservice.client.PatientServiceClient;
import com.hospital.billingservice.dto.InsuranceCalculationResponse;
import com.hospital.billingservice.dto.PatientDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
@Slf4j
public class InsuranceIntegrationService {

    private final PatientServiceClient patientServiceClient;

    @Value("${billing.insurance.default-copay:0}")
    private int defaultCopayPercent;

    public int getCopayPercentForPatient(Long patientId) {
        try {
            PatientDto patient = patientServiceClient.getPatientById(patientId);
            if (patient != null && patient.getInsuranceCode() != null && !patient.getInsuranceCode().trim().isEmpty()) {
                // If patient has health insurance, calculate standard copay rate (e.g. 80% coverage / 20% patient copay)
                // Let's assume standard insurance coverage is 80%, meaning patient copay is 20%
                String code = patient.getInsuranceCode().trim().toUpperCase();
                if (code.startsWith("GD") || code.startsWith("TE")) {
                    // Underprivileged / Children get 100% coverage (0% copay)
                    return 0;
                } else if (code.startsWith("DN") || code.startsWith("HC")) {
                    // Standard employees get 80% coverage (20% copay)
                    return 20;
                }
                return 20; // Default copay for insurance holders
            }
        } catch (Exception e) {
            log.warn("Failed to fetch patient insurance details for patient {}, using default configuration", patientId, e);
        }
        return defaultCopayPercent; // Fallback to config value (0% default copay -> 100% patient payable)
    }

    public InsuranceCalculationResponse calculateInsurance(BigDecimal totalAmount, Long patientId, Long invoiceId) {
        int copayPercent = getCopayPercentForPatient(patientId); // copay is what the patient pays (e.g. 20%)
        
        // Coverage = Total * (100 - copayPercent) / 100
        BigDecimal insuranceCoverage = totalAmount
                .multiply(BigDecimal.valueOf(100 - copayPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        
        BigDecimal patientPayable = totalAmount.subtract(insuranceCoverage);

        return InsuranceCalculationResponse.builder()
                .invoiceId(invoiceId)
                .totalAmount(totalAmount)
                .insuranceCoverage(insuranceCoverage)
                .patientPayable(patientPayable)
                .copayPercent(copayPercent)
                .build();
    }
}
