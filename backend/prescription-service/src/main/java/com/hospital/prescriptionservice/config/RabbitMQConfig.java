package com.hospital.prescriptionservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "prescription.exchange";
    public static final String CREATED_QUEUE = "prescription.created";
    public static final String STATUS_QUEUE = "prescription.status.updated";
    public static final String CREATED_ROUTING_KEY = "prescription.created";
    public static final String STATUS_ROUTING_KEY = "prescription.status.updated";

    @Bean
    public TopicExchange prescriptionExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue prescriptionCreatedQueue() {
        return QueueBuilder.durable(CREATED_QUEUE).build();
    }

    @Bean
    public Queue prescriptionStatusQueue() {
        return QueueBuilder.durable(STATUS_QUEUE).build();
    }

    @Bean
    public Binding bindingPrescriptionCreated() {
        return BindingBuilder.bind(prescriptionCreatedQueue())
                .to(prescriptionExchange())
                .with(CREATED_ROUTING_KEY);
    }

    @Bean
    public Binding bindingPrescriptionStatus() {
        return BindingBuilder.bind(prescriptionStatusQueue())
                .to(prescriptionExchange())
                .with(STATUS_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
