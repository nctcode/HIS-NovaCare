package com.hospital.notificationservice.controller;

import com.hospital.notificationservice.config.NotificationPrincipal;
import com.hospital.notificationservice.domain.NotificationStatus;
import com.hospital.notificationservice.domain.NotificationTemplate;
import com.hospital.notificationservice.dto.NotificationResponse;
import com.hospital.notificationservice.dto.SendNotificationRequest;
import com.hospital.notificationservice.dto.TemplateResponse;
import com.hospital.notificationservice.repository.NotificationTemplateRepository;
import com.hospital.notificationservice.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationTemplateRepository templateRepository;

    @GetMapping
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            @AuthenticationPrincipal NotificationPrincipal principal,
            @RequestParam(value = "status", required = false) String statusStr,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        log.info("Fetching notifications for principal: {}, role: {}", principal.getUsername(), principal.getRoles());
        
        NotificationStatus status = null;
        if (statusStr != null && !statusStr.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusStr)) {
            try {
                status = NotificationStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException ignored) {}
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        // Patients get PATIENT notifications; staff gets STAFF / DOCTOR notifications
        String recipientType = principal.getRoles().contains("PATIENT") ? "PATIENT" : "STAFF";
        if (principal.getRoles().contains("DOCTOR")) {
            recipientType = "DOCTOR";
        }

        Page<NotificationResponse> result = notificationService.getRecipientNotifications(
                principal.getProfileId(),
                recipientType,
                status,
                pageable
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount(@AuthenticationPrincipal NotificationPrincipal principal) {
        String recipientType = principal.getRoles().contains("PATIENT") ? "PATIENT" : "STAFF";
        if (principal.getRoles().contains("DOCTOR")) {
            recipientType = "DOCTOR";
        }
        long count = notificationService.getUnreadCount(principal.getProfileId(), recipientType);
        return ResponseEntity.ok(count);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal NotificationPrincipal principal
    ) {
        String recipientType = principal.getRoles().contains("PATIENT") ? "PATIENT" : "STAFF";
        if (principal.getRoles().contains("DOCTOR")) {
            recipientType = "DOCTOR";
        }
        NotificationResponse response = notificationService.markAsRead(id, principal.getProfileId(), recipientType);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal NotificationPrincipal principal) {
        String recipientType = principal.getRoles().contains("PATIENT") ? "PATIENT" : "STAFF";
        if (principal.getRoles().contains("DOCTOR")) {
            recipientType = "DOCTOR";
        }
        notificationService.markAllAsRead(principal.getProfileId(), recipientType);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal NotificationPrincipal principal
    ) {
        String recipientType = principal.getRoles().contains("PATIENT") ? "PATIENT" : "STAFF";
        if (principal.getRoles().contains("DOCTOR")) {
            recipientType = "DOCTOR";
        }
        notificationService.deleteNotification(id, principal.getProfileId(), recipientType);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/admin/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<NotificationResponse> sendNotificationManual(@Valid @RequestBody SendNotificationRequest request) {
        log.info("Admin manually sending notification to recipient: {}", request.getRecipientId());
        NotificationResponse response = notificationService.sendNotification(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/admin/templates")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TemplateResponse>> getTemplates() {
        List<NotificationTemplate> templates = templateRepository.findAll();
        List<TemplateResponse> responses = templates.stream()
                .map(t -> TemplateResponse.builder()
                        .id(t.getId())
                        .templateCode(t.getTemplateCode())
                        .name(t.getName())
                        .channel(t.getChannel().name())
                        .subjectTemplate(t.getSubjectTemplate())
                        .bodyTemplate(t.getBodyTemplate())
                        .variables(t.getVariables())
                        .active(t.getActive())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }
}
