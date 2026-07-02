package com.hospital.billingservice.client;

import com.hospital.billingservice.config.FeignConfig;
import com.hospital.billingservice.dto.PrescriptionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "PRESCRIPTION-SERVICE", configuration = FeignConfig.class)
public interface PrescriptionServiceClient {

    @GetMapping("/api/v1/prescriptions/{id}")
    PrescriptionDto getPrescriptionById(@PathVariable("id") Long id);
}
