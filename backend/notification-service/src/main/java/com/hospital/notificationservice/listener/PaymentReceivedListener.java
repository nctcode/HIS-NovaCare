package com.hospital.notificationservice.listener;

import com.hospital.notificationservice.config.RabbitMQConfig;
import com.hospital.notificationservice.event.PaymentReceivedEvent;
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
public class PaymentReceivedListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.PAYMENT_RECEIVED_QUEUE)
    public void handlePaymentReceived(PaymentReceivedEvent event) {
        log.info("Received PaymentReceivedEvent for invoiceNo: {}", event.getInvoiceNo());
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("invoiceNo", event.getInvoiceNo());
            variables.put("amount", event.getAmount().toString());
            variables.put("paymentMethod", event.getPaymentMethod());
            variables.put("referenceId", event.getInvoiceId());
            variables.put("referenceType", "PAYMENT");

            // Dispatch SMS Notification
            notificationService.sendFromTemplate("PAYMENT_RECEIVED_SMS", variables, event.getPatientId(), "PATIENT");

            // Dispatch In-App Notification
            notificationService.sendFromTemplate("PAYMENT_RECEIVED_IN_APP", variables, event.getPatientId(), "PATIENT");

            log.info("Processed notifications for payment success: {}", event.getInvoiceNo());
        } catch (Exception e) {
            log.error("Failed to process PaymentReceivedEvent for invoiceNo: {}", event.getInvoiceNo(), e);
        }
    }
}
