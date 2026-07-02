package com.hospital.queueservice.client;

import com.hospital.queueservice.dto.AppointmentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AppointmentServiceClientFallback implements AppointmentServiceClient {

    @Override
    public AppointmentResponse getAppointmentById(Long id) {
        log.warn("[Feign Fallback] Appointment Service is unavailable for id={}", id);
        return null;
    }
}
