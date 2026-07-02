package com.hospital.billingservice.client;

import com.hospital.billingservice.config.FeignConfig;
import com.hospital.billingservice.dto.PatientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE", configuration = FeignConfig.class)
public interface PatientServiceClient {

    @GetMapping("/api/v1/patients/{id}")
    PatientDto getPatientById(@PathVariable("id") Long id);
}
