package com.hospital.pharmacyservice.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dispense_records", indexes = {
        @Index(name = "idx_dispense_presc", columnList = "prescription_id"),
        @Index(name = "idx_dispense_pharm", columnList = "pharmacist_id"),
        @Index(name = "idx_dispense_date", columnList = "dispense_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DispenseRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prescription_id", nullable = false)
    private Long prescriptionId;

    @Column(name = "pharmacist_id", nullable = false)
    private Long pharmacistId;

    @Column(name = "dispense_date", nullable = false)
    @Builder.Default
    private LocalDateTime dispenseDate = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String notes;

    @OneToMany(mappedBy = "dispenseRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DispenseItem> items = new ArrayList<>();

    public void addItem(DispenseItem item) {
        items.add(item);
        item.setDispenseRecord(this);
    }
}
