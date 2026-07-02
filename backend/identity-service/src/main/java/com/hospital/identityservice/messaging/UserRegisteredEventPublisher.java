package com.hospital.identityservice.messaging;

import com.hospital.identityservice.config.RabbitMQConfig;
import com.hospital.identityservice.dto.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publisher bắn event sang patient-service sau khi bệnh nhân tự đăng ký tài khoản.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegisteredEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(UserRegisteredEvent event) {
        log.info("[Publisher] Bắn event UserRegistered: userId={}, username={}",
                event.getUserId(), event.getUsername());
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PATIENT_EXCHANGE,
                RabbitMQConfig.REGISTRATION_ROUTING,
                event
        );
        log.info("[Publisher] Event đã gửi vào Exchange: {}", RabbitMQConfig.PATIENT_EXCHANGE);
    }
}
