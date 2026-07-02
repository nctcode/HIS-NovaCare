package com.hospital.patientservice.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO cho RabbitMQ Event - khi bệnh nhân tự đăng ký tài khoản qua identity-service.
 * Event name: UserRegisteredEvent
 * Queue: patient-registration-queue
 */
@Data
public class UserRegisteredEvent {
    private String userId;       // UUID từ identity-service
    private String username;
    private String email;
    private String phone;        // Nếu có điền khi đăng ký
    private String fullName;     // Nếu có điền khi đăng ký
    private LocalDateTime registeredAt;
}
