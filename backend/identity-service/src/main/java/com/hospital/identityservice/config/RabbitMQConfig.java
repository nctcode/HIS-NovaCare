package com.hospital.identityservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình RabbitMQ cho identity-service (Publisher).
 * Exchange/Queue phải khớp với cấu hình bên patient-service (Consumer).
 */
@Configuration
public class RabbitMQConfig {

    public static final String PATIENT_EXCHANGE     = "novacare.patient.exchange";
    public static final String REGISTRATION_ROUTING = "patient.user.registered";

    @Bean
    public DirectExchange patientExchange() {
        return new DirectExchange(PATIENT_EXCHANGE, true, false);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
