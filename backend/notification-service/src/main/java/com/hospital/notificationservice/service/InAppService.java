package com.hospital.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InAppService {

    public void sendInApp(Long recipientId, String content) {
        log.info("[In-App Notification] Push triggered for recipient: {} content: {}", recipientId, content);
        // DB entry is handled in NotificationService. In-app is ready to be fetched by REST API.
    }
}
