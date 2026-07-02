package com.hospital.notificationservice.client;

import com.hospital.notificationservice.config.FeignConfig;
import com.hospital.notificationservice.dto.StaffDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "IDENTITY-SERVICE", configuration = FeignConfig.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffDto getStaffById(@PathVariable("id") Long id);
}
