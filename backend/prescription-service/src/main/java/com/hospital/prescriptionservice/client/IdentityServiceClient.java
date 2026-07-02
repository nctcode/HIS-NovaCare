package com.hospital.prescriptionservice.client;

import com.hospital.prescriptionservice.config.FeignConfig;
import com.hospital.prescriptionservice.dto.StaffSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "IDENTITY-SERVICE", configuration = FeignConfig.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/summary/{id}")
    StaffSummaryDto getStaffSummary(@PathVariable("id") Long id);
}
