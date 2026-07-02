package com.hospital.queueservice.client;

import com.hospital.queueservice.dto.AppointmentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "APPOINTMENT-SERVICE", fallback = AppointmentServiceClientFallback.class)
public interface AppointmentServiceClient {

    @GetMapping("/api/v1/appointments/{id}")
    AppointmentResponse getAppointmentById(@PathVariable("id") Long id);
}
