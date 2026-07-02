package com.hospital.queueservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueUpdateMessage {
    private Long doctorId;
    private String ticketNumber;
    private String patientName;
    private String status;
    private String message;
}
