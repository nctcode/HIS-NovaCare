package com.hospital.notificationservice.dto;

import com.hospital.notificationservice.domain.NotificationChannel;
import com.hospital.notificationservice.domain.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {

    @NotNull(message = "Recipient ID is required")
    private Long recipientId;

    @NotBlank(message = "Recipient type is required")
    private String recipientType; // PATIENT, DOCTOR, STAFF

    @NotNull(message = "Channel is required")
    private NotificationChannel channel;

    @NotNull(message = "Notification type is required")
    private NotificationType type;

    private String subject;

    @NotBlank(message = "Content is required")
    private String content;

    private Long referenceId;
    private String referenceType;
}
