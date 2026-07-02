package com.hospital.billingservice.scheduler;

import com.hospital.billingservice.service.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueInvoiceScheduler {

    private final InvoiceService invoiceService;

    // Run at 1:00 AM daily
    @Scheduled(cron = "0 0 1 * * *")
    public void checkOverdueInvoices() {
        log.info("Starting scheduled task: checkOverdueInvoices");
        try {
            invoiceService.markOverdueInvoices();
            log.info("Scheduled task checkOverdueInvoices finished successfully");
        } catch (Exception e) {
            log.error("Error occurred while executing scheduled task checkOverdueInvoices", e);
        }
    }
}
