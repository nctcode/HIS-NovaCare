package com.hospital.identityservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * Event bắn sang patient-service khi bệnh nhân tự đăng ký tài khoản online.
 * Được serialize thành JSON và gửi vào RabbitMQ queue.
 */
@Data
public class UserRegisteredEvent {
    private String userId;
    private String username;
    private String email;
    private String phone;
    private String fullName;
    private LocalDateTime registeredAt;
}
