package com.hospital.queueservice.client;

import com.hospital.queueservice.dto.StaffSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "IDENTITY-SERVICE", fallback = IdentityServiceClientFallback.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffSummaryDto getStaffById(@PathVariable("id") Long id);
}
