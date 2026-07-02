package com.hospital.scheduleservice.client;

import com.hospital.scheduleservice.dto.StaffResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "IDENTITY-SERVICE")
public interface IdentityClient {

    @GetMapping("/api/v1/staff/{id}")
    StaffResponse getStaffById(@PathVariable("id") Long id);

    @GetMapping("/api/v1/staff/doctors")
    List<StaffResponse> getAllDoctors();
}
