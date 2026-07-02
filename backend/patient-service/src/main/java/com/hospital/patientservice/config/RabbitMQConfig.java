package com.hospital.patientservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Tên Exchange và Queue — đồng bộ với identity-service
    public static final String PATIENT_EXCHANGE    = "novacare.patient.exchange";
    public static final String REGISTRATION_QUEUE  = "patient-registration-queue";
    public static final String REGISTRATION_ROUTING = "patient.user.registered";

    @Bean
    public DirectExchange patientExchange() {
        return new DirectExchange(PATIENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue registrationQueue() {
        // Durable queue: không mất message khi RabbitMQ restart
        return QueueBuilder.durable(REGISTRATION_QUEUE)
                .withArgument("x-dead-letter-exchange", "novacare.dlx") // Dead Letter Exchange
                .build();
    }

    @Bean
    public Binding registrationBinding(Queue registrationQueue, DirectExchange patientExchange) {
        return BindingBuilder.bind(registrationQueue)
                .to(patientExchange)
                .with(REGISTRATION_ROUTING);
    }

    /** Chuyển object Java <-> JSON tự động khi gửi/nhận message */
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
