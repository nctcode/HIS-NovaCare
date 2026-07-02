package com.hospital.pharmacyservice.client;

import com.hospital.pharmacyservice.config.FeignConfig;
import com.hospital.pharmacyservice.dto.PrescriptionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "PRESCRIPTION-SERVICE", configuration = FeignConfig.class)
public interface PrescriptionServiceClient {

    @GetMapping("/api/v1/prescriptions/{id}")
    PrescriptionResponse getById(@PathVariable("id") Long id);

    @PutMapping("/api/v1/prescriptions/{id}/status")
    PrescriptionResponse updateStatus(@PathVariable("id") Long id, @RequestParam("status") String status);
}
