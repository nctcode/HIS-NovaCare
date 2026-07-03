package com.hospital.labservice.client;

import com.hospital.labservice.config.FeignConfig;
import com.hospital.labservice.dto.StaffDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "IDENTITY-SERVICE", configuration = FeignConfig.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffDto getStaffById(@PathVariable("id") Long id);
}
