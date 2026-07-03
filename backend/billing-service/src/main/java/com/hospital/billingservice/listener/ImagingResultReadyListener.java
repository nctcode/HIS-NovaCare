package com.hospital.billingservice.listener;

import com.hospital.billingservice.config.RabbitMQConfig;
import com.hospital.billingservice.event.ImagingResultReadyEvent;
import com.hospital.billingservice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ImagingResultReadyListener {

    private final InvoiceService invoiceService;

    @RabbitListener(queues = RabbitMQConfig.BILLING_RIS_RESULT_READY_QUEUE)
    public void handleImagingResultReady(ImagingResultReadyEvent event) {
        log.info("Received ImagingResultReadyEvent for order code: {}", event.getOrderCode());
        try {
            invoiceService.addImagingChargeToInvoice(event);
            log.info("Successfully processed billing for imaging order: {}", event.getOrderCode());
        } catch (Exception e) {
            log.error("Failed to process ImagingResultReadyEvent for order: {}", event.getOrderCode(), e);
        }
    }
}
