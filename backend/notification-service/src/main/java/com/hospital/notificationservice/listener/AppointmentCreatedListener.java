package com.hospital.notificationservice.listener;

import com.hospital.notificationservice.config.RabbitMQConfig;
import com.hospital.notificationservice.event.AppointmentCreatedEvent;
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
public class AppointmentCreatedListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = RabbitMQConfig.APPOINTMENT_CREATED_QUEUE)
    public void handleAppointmentCreated(AppointmentCreatedEvent event) {
        log.info("Received AppointmentCreatedEvent for code: {}", event.getAppointmentCode());
        try {
            Map<String, Object> variables = new HashMap<>();
            variables.put("patientName", event.getPatientName());
            variables.put("doctorName", event.getDoctorName());
            variables.put("appointmentDate", event.getAppointmentDate().toString());
            variables.put("slotTime", event.getSlotTime().toString());
            variables.put("appointmentCode", event.getAppointmentCode());
            variables.put("reason", event.getReason());
            variables.put("referenceId", event.getAppointmentId());
            variables.put("referenceType", "APPOINTMENT");

            // Send confirmation email
            notificationService.sendFromTemplate("APPOINTMENT_CONFIRMATION_EMAIL", variables, event.getPatientId(), "PATIENT");

            // Also queue SMS confirmation
            notificationService.sendFromTemplate("APPOINTMENT_REMINDER_SMS", variables, event.getPatientId(), "PATIENT");
            
            // Log success
            log.info("Processed notifications for appointment: {}", event.getAppointmentCode());
        } catch (Exception e) {
            log.error("Failed to process AppointmentCreatedEvent for code: {}", event.getAppointmentCode(), e);
        }
    }
}
