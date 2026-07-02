package com.hospital.queueservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QueueTicketRequest {

    @NotNull(message = "Appointment ID is required")
    private Long appointmentId;
}
