package com.hospital.pharmacyservice.scheduler;

import com.hospital.pharmacyservice.domain.InventoryBatch;
import com.hospital.pharmacyservice.domain.InventoryTransaction;
import com.hospital.pharmacyservice.domain.TransactionType;
import com.hospital.pharmacyservice.repository.InventoryBatchRepository;
import com.hospital.pharmacyservice.repository.InventoryTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BatchExpiryScheduler {

    private final InventoryBatchRepository batchRepository;
    private final InventoryTransactionRepository transactionRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void checkExpiredBatches() {
        log.info("Starting scheduled batch expiry check...");
        LocalDate today = LocalDate.now();

        List<InventoryBatch> expiredBatches = batchRepository
                .findByExpiryDateLessThanAndRemainingQuantityGreaterThanAndActiveTrue(today, 0);

        if (expiredBatches.isEmpty()) {
            log.info("No expired inventory batches found.");
            return;
        }

        log.info("Found {} expired inventory batches. Expiring them...", expiredBatches.size());

        for (InventoryBatch batch : expiredBatches) {
            batch.setActive(false);
            batchRepository.save(batch);

            // Record transaction log for the expiration
            InventoryTransaction tx = InventoryTransaction.builder()
                    .medicine(batch.getMedicine())
                    .batch(batch)
                    .transactionType(TransactionType.EXPIRED)
                    .quantityChange(-batch.getRemainingQuantity())
                    .referenceId(batch.getId())
                    .referenceType("BATCH")
                    .performedBy("SYSTEM")
                    .notes("Hết hạn sử dụng tự động chuyển kho hỏng. Số lượng hủy: " + batch.getRemainingQuantity())
                    .build();

            transactionRepository.save(tx);
        }

        log.info("Finished batch expiry checks.");
    }
}
