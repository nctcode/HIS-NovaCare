package com.hospital.risservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ImagingScheduleRequest {
    @NotNull(message = "Schedule time is required")
    private LocalDateTime scheduledAt;

    @NotBlank(message = "Room number/text is required")
    private String roomId;
}
