package com.hospital.labservice.event;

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
public class LabOrderCreatedEvent implements Serializable {
    private Long labOrderId;
    private String orderCode;
    private Long encounterId;
    private Long patientId;
    private Long doctorId;
    private String testCode;
    private String testName;
    private String priority;
    private LocalDateTime orderedAt;
}
