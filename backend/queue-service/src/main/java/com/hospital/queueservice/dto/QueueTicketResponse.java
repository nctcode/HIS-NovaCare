package com.hospital.queueservice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hospital.queueservice.domain.QueueStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class QueueTicketResponse {
    private Long id;
    private String ticketNumber;
    private Long appointmentId;
    
    // Patient Info
    private Long patientId;
    private String patientName;
    
    // Doctor Info
    private Long doctorId;
    private String doctorName;
    
    private Integer priority;
    private String priorityLabel;
    private QueueStatus queueStatus;
    private String queueStatusDisplay;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime calledTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
