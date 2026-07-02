package com.hospital.prescriptionservice.client;

import com.hospital.prescriptionservice.config.FeignConfig;
import com.hospital.prescriptionservice.dto.EncounterResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "EMR-SERVICE", configuration = FeignConfig.class)
public interface EncounterServiceClient {

    @GetMapping("/api/v1/emr/encounters/{id}")
    EncounterResponseDto getEncounterById(@PathVariable("id") Long id);
}
