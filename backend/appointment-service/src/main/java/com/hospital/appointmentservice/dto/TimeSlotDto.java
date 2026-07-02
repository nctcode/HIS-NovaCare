package com.hospital.appointmentservice.dto;

import lombok.Data;

import java.time.LocalTime;

/**
 * Time slot DTO received from Schedule Service Feign client.
 * Maps to TimeSlotResponse in schedule-service.
 */
@Data
public class TimeSlotDto {
    private Long scheduleId;
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxPatients;
    private boolean available;
    private int bookedCount;
    private int remaining;
}
