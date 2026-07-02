package com.hospital.scheduleservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalTime;

/**
 * Represents an available time slot returned by the /slots endpoint.
 * This is used by Appointment Service to check availability.
 */
@Data
@Builder
public class TimeSlotResponse {
    private Long scheduleId;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxPatients;
    private boolean available;
}
