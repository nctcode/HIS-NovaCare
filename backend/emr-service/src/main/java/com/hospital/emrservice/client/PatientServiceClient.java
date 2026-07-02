package com.hospital.emrservice.client;

import com.hospital.emrservice.dto.PatientSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE", configuration = com.hospital.emrservice.config.FeignConfig.class)
public interface PatientServiceClient {

    @GetMapping("/api/v1/patients/{id}")
    PatientSummaryDto getPatientById(@PathVariable("id") Long id);
}
