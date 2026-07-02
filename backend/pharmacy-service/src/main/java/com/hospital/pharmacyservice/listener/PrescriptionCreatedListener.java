package com.hospital.pharmacyservice.listener;

import com.hospital.pharmacyservice.config.RabbitMQConfig;
import com.hospital.pharmacyservice.event.PrescriptionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PrescriptionCreatedListener {

    @RabbitListener(queues = RabbitMQConfig.PRESCRIPTION_CREATED_QUEUE)
    public void handlePrescriptionCreated(PrescriptionCreatedEvent event) {
        log.info("Received PrescriptionCreatedEvent from RabbitMQ: prescription ID: {}, code: {}, totalAmount: {}",
                event.getPrescriptionId(), event.getPrescriptionNo(), event.getTotalAmount());
        // In a real clinic, this could trigger a WebSocket notification to the pharmacists' screens.
    }
}
