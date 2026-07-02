package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.PatientSummaryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Fallback for PatientServiceClient when Patient Service is unavailable.
 * Returns null so that service layer can throw PatientNotFoundException.
 */
@Slf4j
@Component
public class PatientServiceClientFallback implements PatientServiceClient {

    @Override
    public PatientSummaryDto getPatientById(Long id) {
        log.warn("[Feign Fallback] Patient Service unavailable for patientId={}", id);
        return null;
    }
}
