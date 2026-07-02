package com.hospital.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {

    @Value("${sms.from-number:+1234567890}")
    private String fromNumber;

    public void sendSms(String toPhone, String messageContent) {
        log.info("[SMS Twilio] Preparing SMS to: {} from: {}", toPhone, fromNumber);
        
        // Simulating SMS transmission
        log.info("[SMS Twilio dispatch mock]\nRecipient: {}\nContent: {}", toPhone, messageContent);
    }
}
