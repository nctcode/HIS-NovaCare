package com.hospital.billingservice.listener;

import com.hospital.billingservice.config.RabbitMQConfig;
import com.hospital.billingservice.event.LabResultReadyEvent;
import com.hospital.billingservice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class LabResultReadyListener {

    private final InvoiceService invoiceService;

    @RabbitListener(queues = RabbitMQConfig.BILLING_LAB_RESULT_READY_QUEUE)
    public void handleLabResultReady(LabResultReadyEvent event) {
        log.info("Received LabResultReadyEvent for order code: {}", event.getOrderCode());
        try {
            invoiceService.addLabChargeToInvoice(event);
            log.info("Successfully processed billing for lab order: {}", event.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to process LabResultReadyEvent for order: {}", event.getOrderCode(), e);
        }
    }
}
