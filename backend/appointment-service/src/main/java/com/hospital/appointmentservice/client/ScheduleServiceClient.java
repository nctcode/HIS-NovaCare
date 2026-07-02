package com.hospital.appointmentservice.client;

import com.hospital.appointmentservice.dto.TimeSlotDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@FeignClient(name = "SCHEDULE-SERVICE", fallback = ScheduleServiceClientFallback.class)
public interface ScheduleServiceClient {

    @GetMapping("/api/v1/schedule/doctor/{doctorId}/slots")
    List<TimeSlotDto> getAvailableSlots(
            @PathVariable("doctorId") Long doctorId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}
