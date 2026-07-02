package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.PatientSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PATIENT-SERVICE", fallback = PatientServiceClientFallback.class)
public interface PatientServiceClient {

    @GetMapping("/api/v1/patients/{id}")
    PatientSummaryDto getPatientById(@PathVariable("id") Long id);
}
