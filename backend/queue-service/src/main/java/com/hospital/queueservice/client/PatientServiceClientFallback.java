package com.hospital.queueservice.client;

import com.hospital.queueservice.dto.PatientSummaryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PatientServiceClientFallback implements PatientServiceClient {

    @Override
    public PatientSummaryDto getPatientById(Long id) {
        log.warn("[Feign Fallback] Patient Service is unavailable for patientId={}", id);
        return null;
    }
}
