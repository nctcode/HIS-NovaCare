package com.hospital.patientservice.messaging;

import com.hospital.patientservice.dto.UserRegisteredEvent;
import com.hospital.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Lắng nghe event từ identity-service qua RabbitMQ.
 * Khi nhận UserRegisteredEvent, tự động tạo hồ sơ bệnh nhân "PENDING_SETUP".
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PatientRegistrationListener {

    private final PatientService patientService;

    @RabbitListener(queues = "${rabbitmq.queue.patient-registration}")
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("[Listener] Nhận event từ queue: userId={}", event.getUserId());
        try {
            patientService.handleUserRegisteredEvent(event);
            log.info("[Listener] Xử lý thành công cho userId={}", event.getUserId());
        } catch (Exception e) {
            log.error("[Listener] Lỗi xử lý event userId={}: {}", event.getUserId(), e.getMessage());
            // Spring AMQP sẽ tự chuyển sang Dead Letter Queue nếu throw exception
            throw e;
        }
    }
}
