package com.hospital.queueservice.client;

import com.hospital.queueservice.dto.StaffSummaryDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class IdentityServiceClientFallback implements IdentityServiceClient {

    @Override
    public StaffSummaryDto getStaffById(Long id) {
        log.warn("[Feign Fallback] Identity Service is unavailable for staffId={}", id);
        return null;
    }
}
