package com.hospital.emrservice.client;

import com.hospital.emrservice.dto.StaffSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "IDENTITY-SERVICE", configuration = com.hospital.emrservice.config.FeignConfig.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffSummaryDto getStaffById(@PathVariable("id") Long id);
}
