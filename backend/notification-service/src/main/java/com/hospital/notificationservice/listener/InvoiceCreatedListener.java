package com.hospital.notificationservice.listener;

import com.hospital.notificationservice.config.RabbitMQConfig;
import com.hospital.notificationservice.event.InvoiceCreatedEvent;
import com.hospital.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceCreatedListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.INVOICE_CREATED_QUEUE)
    public void handleInvoiceCreated(InvoiceCreatedEvent event) {
        log.info("Received InvoiceCreatedEvent for invoiceNo: {}", event.getInvoiceNo());
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("invoiceNo", event.getInvoiceNo());
            variables.put("totalAmount", event.getTotalAmount().toString());
            variables.put("patientPayable", event.getPatientPayable().toString());
            variables.put("referenceId", event.getInvoiceId());
            variables.put("referenceType", "INVOICE");

            // Dispatch Email Notification
            notificationService.sendFromTemplate("INVOICE_CREATED_EMAIL", variables, event.getPatientId(), "PATIENT");

            // Dispatch In-App Notification
            notificationService.sendFromTemplate("INVOICE_CREATED_IN_APP", variables, event.getPatientId(), "PATIENT");

            log.info("Processed notifications for invoice creation: {}", event.getInvoiceNo());
        } catch (Exception e) {
            log.error("Failed to process InvoiceCreatedEvent for invoiceNo: {}", event.getInvoiceNo(), e);
        }
    }
}
