package com.hospital.notificationservice.listener;

import com.hospital.notificationservice.config.RabbitMQConfig;
import com.hospital.notificationservice.event.PrescriptionDispensedEvent;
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
public class PrescriptionDispensedListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.PRESCRIPTION_DISPENSED_QUEUE)
    public void handlePrescriptionDispensed(PrescriptionDispensedEvent event) {
        log.info("Received PrescriptionDispensedEvent for prescriptionId: {}", event.getPrescriptionId());
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("prescriptionId", event.getPrescriptionId().toString());
            variables.put("dispenseRecordId", event.getDispenseRecordId().toString());
            variables.put("totalAmount", event.getTotalAmount().toString());
            variables.put("notes", event.getNotes() != null ? event.getNotes() : "");
            variables.put("referenceId", event.getPrescriptionId());
            variables.put("referenceType", "PRESCRIPTION");

            // Dispatch Prescription Email Notification
            notificationService.sendFromTemplate("PRESCRIPTION_DISPENSED_EMAIL", variables, event.getPatientId(), "PATIENT");

            // Dispatch In-App Notification
            notificationService.sendFromTemplate("PRESCRIPTION_DISPENSED_IN_APP", variables, event.getPatientId(), "PATIENT");

            log.info("Processed notifications for prescription: {}", event.getPrescriptionId());
        } catch (Exception e) {
            log.error("Failed to process PrescriptionDispensedEvent for prescriptionId: {}", event.getPrescriptionId(), e);
        }
    }
}
