package com.hospital.notificationservice.client;

import com.hospital.notificationservice.config.FeignConfig;
import com.hospital.notificationservice.dto.PatientDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE", configuration = FeignConfig.class)
public interface PatientServiceClient {

    @GetMapping("/api/v1/patients/{id}")
    PatientDto getPatientById(@PathVariable("id") Long id);
}
