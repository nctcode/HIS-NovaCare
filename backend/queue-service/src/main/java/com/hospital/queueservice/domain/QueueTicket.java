package com.hospital.queueservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "queue_tickets")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class QueueTicket extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "ticket_number", nullable = false, unique = true, length = 50)
    private String ticketNumber;

    @Column(name = "appointment_id")
    private Long appointmentId;

    @NotNull
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @NotNull
    @Column(name = "doctor_id", nullable = false)
    private Long doctorId;

    @NotNull
    @Min(1)
    @Max(4)
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 4;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "queue_status", nullable = false, length = 30)
    @Builder.Default
    private QueueStatus queueStatus = QueueStatus.WAITING;

    @Column(name = "called_time")
    private LocalDateTime calledTime;

    @Column(name = "completed_time")
    private LocalDateTime completedTime;
}
