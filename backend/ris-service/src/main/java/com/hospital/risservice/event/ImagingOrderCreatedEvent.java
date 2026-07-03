package com.hospital.risservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImagingOrderCreatedEvent implements Serializable {
    private Long imagingOrderId;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private Long doctorId;
    private String modalityCode;
    private String priority;
    private LocalDateTime orderedAt;
}
