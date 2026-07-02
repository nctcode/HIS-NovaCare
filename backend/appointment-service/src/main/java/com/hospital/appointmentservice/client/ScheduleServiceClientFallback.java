package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.TimeSlotDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class ScheduleServiceClientFallback implements ScheduleServiceClient {

    @Override
    public List<TimeSlotDto> getAvailableSlots(Long doctorId, LocalDate date) {
        log.warn("[Feign Fallback] Schedule Service unavailable for doctorId={}, date={}", doctorId, date);
        return Collections.emptyList();
    }
}
