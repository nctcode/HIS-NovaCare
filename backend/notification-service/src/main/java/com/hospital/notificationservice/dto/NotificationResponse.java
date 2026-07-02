package com.hospital.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String notificationId;
    private Long recipientId;
    private String recipientType;
    private String channel;
    private String type;
    private String subject;
    private String content;
    private String status;
    private Long referenceId;
    private String referenceType;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    private String errorMessage;
    private Integer retryCount;
    private LocalDateTime createdAt;
}
