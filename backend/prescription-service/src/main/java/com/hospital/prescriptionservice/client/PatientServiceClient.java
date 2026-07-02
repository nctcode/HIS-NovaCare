package com.hospital.prescriptionservice.client;

import com.hospital.prescriptionservice.config.FeignConfig;
import com.hospital.prescriptionservice.dto.PatientSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE", configuration = FeignConfig.class)
public interface PatientServiceClient {

    @GetMapping("/api/v1/patients/summary/{id}")
    PatientSummaryDto getPatientSummary(@PathVariable("id") Long id);
}
