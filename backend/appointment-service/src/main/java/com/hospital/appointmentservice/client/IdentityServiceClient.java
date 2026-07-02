package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.StaffSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "IDENTITY-SERVICE", fallback = IdentityServiceClientFallback.class)
public interface IdentityServiceClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffSummaryDto getStaffById(@PathVariable("id") Long id);

    @GetMapping("/api/v1/staff/doctors")
    List<StaffSummaryDto> getAllDoctors();
}
