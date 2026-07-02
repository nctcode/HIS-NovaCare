package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.StaffSummaryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class IdentityServiceClientFallback implements IdentityServiceClient {

    @Override
    public StaffSummaryDto getStaffById(Long id) {
        log.warn("[Feign Fallback] Identity Service unavailable for staffId={}", id);
        return null;
    }

    @Override
    public List<StaffSummaryDto> getAllDoctors() {
        log.warn("[Feign Fallback] Identity Service unavailable - getAllDoctors()");
        return Collections.emptyList();
    }
}
