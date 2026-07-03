package com.hospital.labservice.client;

import com.hospital.labservice.config.FeignConfig;
import com.hospital.labservice.dto.EncounterDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "EMR-SERVICE", configuration = FeignConfig.class)
public interface EncounterServiceClient {

    @GetMapping("/api/v1/emr/encounters/{id}")
    EncounterDto getEncounterById(@PathVariable("id") Long id);
}
