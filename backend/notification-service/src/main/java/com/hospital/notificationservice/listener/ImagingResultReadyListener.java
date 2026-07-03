package com.hospital.notificationservice.listener;

import com.hospital.notificationservice.config.RabbitMQConfig;
import com.hospital.notificationservice.event.ImagingResultReadyEvent;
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
public class ImagingResultReadyListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.IMAGING_RESULT_READY_QUEUE)
    public void handleImagingResultReady(ImagingResultReadyEvent event) {
        log.info("Received ImagingResultReadyEvent for order code: {}", event.getOrderCode());
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("orderCode", event.getOrderCode());
            variables.put("modalityName", event.getModalityName());
            variables.put("findings", event.getFindings() != null ? event.getFindings() : "");
            variables.put("impression", event.getImpression() != null ? event.getImpression() : "");
            variables.put("recommendations", event.getRecommendations() != null ? event.getRecommendations() : "");
            variables.put("referenceId", event.getImagingOrderId());
            variables.put("referenceType", "RIS");

            // Send notification to Patient (Email + In-App)
            if (event.getPatientId() != null) {
                notificationService.sendFromTemplate("IMAGING_RESULT_READY_EMAIL", variables, event.getPatientId(), "PATIENT");
                notificationService.sendFromTemplate("IMAGING_RESULT_READY_IN_APP", variables, event.getPatientId(), "PATIENT");
            }

            // Send notification to Ordering Doctor (In-App)
            if (event.getDoctorId() != null) {
                notificationService.sendFromTemplate("IMAGING_RESULT_READY_DOCTOR_IN_APP", variables, event.getDoctorId(), "DOCTOR");
            }

            log.info("Processed notifications for imaging order: {}", event.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to process ImagingResultReadyEvent for order: {}", event.getOrderCode(), e);
        }
    }
}
