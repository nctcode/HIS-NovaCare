package com.hospital.pharmacyservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "inventory_batches", indexes = {
        @Index(name = "idx_inv_batch_med", columnList = "medicine_id"),
        @Index(name = "idx_inv_batch_no", columnList = "batch_no"),
        @Index(name = "idx_inv_batch_expiry", columnList = "expiry_date"),
        @Index(name = "idx_inv_batch_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryBatch extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @NotBlank(message = "Số lô không được để trống")
    @Column(name = "batch_no", nullable = false, length = 100)
    private String batchNo;

    @NotNull(message = "Số lượng nhập không được để trống")
    @Min(value = 0, message = "Số lượng nhập phải lớn hơn hoặc bằng 0")
    @Column(nullable = false)
    private Integer quantity;

    @NotNull(message = "Số lượng còn lại không được để trống")
    @Min(value = 0, message = "Số lượng còn lại phải lớn hơn hoặc bằng 0")
    @Column(name = "remaining_quantity", nullable = false)
    private Integer remainingQuantity;

    @Column(name = "unit_cost", precision = 18, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "manufacture_date")
    private LocalDate manufactureDate;

    @NotNull(message = "Hạn sử dụng không được để trống")
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @NotNull(message = "Ngày nhận hàng không được để trống")
    @Column(name = "received_date", nullable = false)
    private LocalDate receivedDate;

    @Column(length = 255)
    private String supplier;

    @Column(name = "invoice_no", length = 100)
    private String invoiceNo;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;
}
