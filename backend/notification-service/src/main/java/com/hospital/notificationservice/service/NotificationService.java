package com.hospital.notificationservice.service;

import com.hospital.notificationservice.client.IdentityServiceClient;
import com.hospital.notificationservice.client.PatientServiceClient;
import com.hospital.notificationservice.domain.*;
import com.hospital.notificationservice.dto.*;
import com.hospital.notificationservice.exception.NotificationNotFoundException;
import com.hospital.notificationservice.exception.TemplateNotFoundException;
import com.hospital.notificationservice.repository.NotificationRepository;
import com.hospital.notificationservice.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRepository templateRepository;
    
    private final PatientServiceClient patientServiceClient;
    private final IdentityServiceClient identityServiceClient;
    
    private final EmailService emailService;
    private final SmsService smsService;
    private final InAppService inAppService;

    @Value("${notification.prefix:NOT}")
    private String notificationPrefix;

    @Transactional
    public NotificationResponse sendNotification(SendNotificationRequest request) {
        String serialNo = generateNotificationId();
        
        Notification notification = Notification.builder()
                .notificationId(serialNo)
                .recipientId(request.getRecipientId())
                .recipientType(request.getRecipientType())
                .channel(request.getChannel())
                .type(request.getType())
                .subject(request.getSubject())
                .content(request.getContent())
                .referenceId(request.getReferenceId())
                .referenceType(request.getReferenceType())
                .status(NotificationStatus.PENDING)
                .retryCount(0)
                .build();

        notification = notificationRepository.save(notification);
        dispatch(notification);
        notification = notificationRepository.save(notification);

        return mapToResponse(notification);
    }

    @Transactional
    public void sendFromTemplate(String templateCode, Map<String, Object> variables, Long recipientId, String recipientType) {
        NotificationTemplate template = templateRepository.findByTemplateCodeAndActiveTrue(templateCode)
                .orElseThrow(() -> new TemplateNotFoundException("Không tìm thấy mẫu thông báo hoạt động: " + templateCode));

        String subject = template.getSubjectTemplate();
        String content = template.getBodyTemplate();

        // Render placeholders (e.g. ${patientName} -> Nguyen Van A)
        if (variables != null) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() != null ? String.valueOf(entry.getValue()) : "";
                if (subject != null) {
                    subject = subject.replace("${" + key + "}", value);
                }
                content = content.replace("${" + key + "}", value);
            }
        }

        SendNotificationRequest request = SendNotificationRequest.builder()
                .recipientId(recipientId)
                .recipientType(recipientType)
                .channel(template.getChannel())
                .type(getNotificationTypeFromTemplateCode(templateCode))
                .subject(subject)
                .content(content)
                .build();

        // Append references if present in variables
        if (variables != null) {
            if (variables.containsKey("referenceId")) {
                try {
                    request.setReferenceId(Long.parseLong(String.valueOf(variables.get("referenceId"))));
                } catch (Exception ignored) {}
            }
            if (variables.containsKey("referenceType")) {
                request.setReferenceType(String.valueOf(variables.get("referenceType")));
            }
        }

        sendNotification(request);
    }

    private void dispatch(Notification notification) {
        try {
            String destination = getDestination(notification.getRecipientId(), notification.getRecipientType(), notification.getChannel());
            
            if (notification.getChannel() == NotificationChannel.EMAIL) {
                if (destination == null || destination.trim().isEmpty()) {
                    throw new IllegalArgumentException("Không tìm thấy email người nhận");
                }
                emailService.sendEmail(destination, notification.getSubject(), notification.getContent());
            } else if (notification.getChannel() == NotificationChannel.SMS) {
                if (destination == null || destination.trim().isEmpty()) {
                    throw new IllegalArgumentException("Không tìm thấy số điện thoại người nhận");
                }
                smsService.sendSms(destination, notification.getContent());
            } else if (notification.getChannel() == NotificationChannel.IN_APP) {
                inAppService.sendInApp(notification.getRecipientId(), notification.getContent());
            }

            notification.setStatus(NotificationStatus.SENT);
            notification.setSentAt(LocalDateTime.now());
            notification.setErrorMessage(null);
        } catch (Exception e) {
            log.error("Failed to send notification ID {}: {}", notification.getNotificationId(), e.getMessage());
            notification.setStatus(NotificationStatus.FAILED);
            notification.setErrorMessage(e.getMessage());
            notification.setRetryCount(notification.getRetryCount() + 1);
        }
    }

    private String getDestination(Long recipientId, String recipientType, NotificationChannel channel) {
        if ("PATIENT".equals(recipientType)) {
            try {
                PatientDto patient = patientServiceClient.getPatientById(recipientId);
                if (patient != null) {
                    return channel == NotificationChannel.EMAIL ? patient.getEmail() : patient.getPhone();
                }
            } catch (Exception e) {
                log.warn("Failed to retrieve patient details via Feign for ID: {}", recipientId);
            }
        } else if ("DOCTOR".equals(recipientType) || "STAFF".equals(recipientType)) {
            try {
                StaffDto staff = identityServiceClient.getStaffById(recipientId);
                if (staff != null) {
                    return channel == NotificationChannel.EMAIL ? staff.getEmail() : null; // Staff channels usually email/in-app
                }
            } catch (Exception e) {
                log.warn("Failed to retrieve staff details via Feign for ID: {}", recipientId);
            }
        }
        return null;
    }

    private NotificationType getNotificationTypeFromTemplateCode(String code) {
        if (code.contains("APPOINTMENT_CONFIRMATION")) return NotificationType.APPOINTMENT_CONFIRMATION;
        if (code.contains("APPOINTMENT_REMINDER")) return NotificationType.APPOINTMENT_REMINDER;
        if (code.contains("PRESCRIPTION_DISPENSED")) return NotificationType.PRESCRIPTION_DISPENSED;
        if (code.contains("INVOICE_CREATED")) return NotificationType.INVOICE_CREATED;
        if (code.contains("PAYMENT_RECEIVED")) return NotificationType.PAYMENT_RECEIVED;
        if (code.contains("LAB_RESULT")) return NotificationType.LAB_RESULT_READY;
        if (code.contains("IMAGING_RESULT")) return NotificationType.IMAGING_RESULT_READY;
        return NotificationType.SYSTEM_ALERT;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getRecipientNotifications(Long recipientId, String recipientType, NotificationStatus status, Pageable pageable) {
        Page<Notification> list;
        if (status != null) {
            list = notificationRepository.findByRecipientAndStatus(recipientId, recipientType, status, pageable);
        } else {
            list = notificationRepository.findByRecipientIdAndRecipientTypeOrderByCreatedAtDesc(recipientId, recipientType, pageable);
        }
        return list.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long recipientId, String recipientType) {
        return notificationRepository.countUnreadInAppNotifications(recipientId, recipientType);
    }

    @Transactional
    public NotificationResponse markAsRead(Long id, Long recipientId, String recipientType) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Không tìm thấy thông báo ID: " + id));

        if (!notification.getRecipientId().equals(recipientId) || !notification.getRecipientType().equals(recipientType)) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không sở hữu thông báo này");
        }

        if (notification.getReadAt() == null) {
            notification.setReadAt(LocalDateTime.now());
            notification.setStatus(NotificationStatus.READ);
            notification = notificationRepository.save(notification);
        }
        return mapToResponse(notification);
    }

    @Transactional
    public void markAllAsRead(Long recipientId, String recipientType) {
        notificationRepository.markAllAsRead(recipientId, recipientType, LocalDateTime.now());
    }

    @Transactional
    public void deleteNotification(Long id, Long recipientId, String recipientType) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Không tìm thấy thông báo ID: " + id));

        if (!notification.getRecipientId().equals(recipientId) || !notification.getRecipientType().equals(recipientType)) {
            throw new org.springframework.security.access.AccessDeniedException("Bạn không sở hữu thông báo này");
        }

        notificationRepository.delete(notification);
    }

    // Cron job: run retry on failed notifications every 5 minutes
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void retryFailedNotifications() {
        log.info("[Scheduler] Starting failed notifications retry check");
        List<Notification> failedList = notificationRepository.findByStatusAndRetryCountLessThan(NotificationStatus.FAILED, 3);
        for (Notification notification : failedList) {
            log.info("[Scheduler] Retrying notification ID {}, retry count {}", notification.getNotificationId(), notification.getRetryCount());
            dispatch(notification);
            notificationRepository.save(notification);
        }
    }

    // Cron job: run daily at 2:00 AM to delete notifications older than 90 days
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldNotifications() {
        log.info("[Scheduler] Running old notifications cleanup task");
        LocalDateTime cutoff = LocalDateTime.now().minusDays(90);
        int deleted = notificationRepository.deleteNotificationsOlderThan(cutoff);
        log.info("[Scheduler] Deleted {} notification logs older than 90 days", deleted);
    }

    private synchronized String generateNotificationId() {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = notificationPrefix + "-" + year + "-";
        
        String maxId = notificationRepository.findMaxNotificationId(prefix + "%");
        long nextSeq = 1;
        
        if (maxId != null && maxId.length() > prefix.length()) {
            String seqStr = maxId.substring(prefix.length());
            try {
                nextSeq = Long.parseLong(seqStr) + 1;
            } catch (NumberFormatException e) {
                log.warn("Failed to parse sequence number from notification ID: {}", maxId);
            }
        }
        
        return prefix + String.format("%05d", nextSeq);
    }

    private NotificationResponse mapToResponse(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .notificationId(notification.getNotificationId())
                .recipientId(notification.getRecipientId())
                .recipientType(notification.getRecipientType())
                .channel(notification.getChannel().name())
                .type(notification.getType().name())
                .subject(notification.getSubject())
                .content(notification.getContent())
                .status(notification.getStatus().name())
                .referenceId(notification.getReferenceId())
                .referenceType(notification.getReferenceType())
                .sentAt(notification.getSentAt())
                .readAt(notification.getReadAt())
                .errorMessage(notification.getErrorMessage())
                .retryCount(notification.getRetryCount())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
