package com.hospital.billingservice.listener;

import com.hospital.billingservice.config.RabbitMQConfig;
import com.hospital.billingservice.event.PrescriptionDispensedEvent;
import com.hospital.billingservice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PrescriptionDispensedListener {

    private final InvoiceService invoiceService;

    @RabbitListener(queues = RabbitMQConfig.BILLING_PRESCRIPTION_DISPENSED_QUEUE)
    public void handlePrescriptionDispensed(PrescriptionDispensedEvent event) {
        log.info("Received PrescriptionDispensedEvent for prescriptionId: {}", event.getPrescriptionId());
        try {
            invoiceService.addPrescriptionToInvoice(event.getPrescriptionId(), event);
        } catch (Exception e) {
            log.error("Failed to process PrescriptionDispensedEvent for prescriptionId: {}", event.getPrescriptionId(), e);
        }
    }
}
