package com.hospital.pharmacyservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "dispense_items", indexes = {
        @Index(name = "idx_dispense_item_rec", columnList = "dispense_record_id"),
        @Index(name = "idx_dispense_item_presc", columnList = "prescription_item_id"),
        @Index(name = "idx_dispense_item_batch", columnList = "batch_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispense_record_id", nullable = false)
    private DispenseRecord dispenseRecord;

    @Column(name = "prescription_item_id", nullable = false)
    private Long prescriptionItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private InventoryBatch batch;

    @Column(name = "quantity_dispensed", nullable = false)
    private Integer quantityDispensed;

    @Column(name = "unit_price_at_dispense", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPriceAtDispense;
}
