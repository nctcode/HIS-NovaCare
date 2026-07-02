package com.hospital.billingservice.listener;

import com.hospital.billingservice.config.RabbitMQConfig;
import com.hospital.billingservice.event.EncounterCompletedEvent;
import com.hospital.billingservice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EncounterCompletedListener {

    private final InvoiceService invoiceService;

    @RabbitListener(queues = RabbitMQConfig.BILLING_ENCOUNTER_COMPLETED_QUEUE)
    public void handleEncounterCompleted(EncounterCompletedEvent event) {
        log.info("Received EncounterCompletedEvent for encounterId: {}", event.getEncounterId());
        try {
            invoiceService.createInvoiceForEncounter(event.getEncounterId());
        } catch (Exception e) {
            log.error("Failed to process EncounterCompletedEvent for encounterId: {}", event.getEncounterId(), e);
        }
    }
}
