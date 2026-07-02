package com.hospital.appointmentservice.dto;

import com.hospital.appointmentservice.domain.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private AppointmentStatus status;
}
