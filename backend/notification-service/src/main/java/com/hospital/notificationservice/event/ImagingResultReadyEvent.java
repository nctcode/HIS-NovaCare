package com.hospital.notificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingResultReadyEvent implements Serializable {
    private Long imagingOrderId;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private Long doctorId;
    private String modalityCode;
    private String modalityName;
    private String findings;
    private String impression;
    private String recommendations;
    private Boolean isUrgent;
    private BigDecimal price;
    private BigDecimal contrastPrice;
    private Boolean requiresContrast;
    private LocalDateTime completedAt;
}
