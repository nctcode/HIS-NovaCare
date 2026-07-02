package com.hospital.emrservice.client;

import com.hospital.emrservice.dto.AppointmentSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "APPOINTMENT-SERVICE", configuration = com.hospital.emrservice.config.FeignConfig.class)
public interface AppointmentServiceClient {

    @GetMapping("/api/v1/appointments/{id}")
    AppointmentSummaryDto getAppointmentById(@PathVariable("id") Long id);
}
