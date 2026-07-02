package com.hospital.pharmacyservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String BILLING_EXCHANGE = "billing.exchange";
    public static final String PRESCRIPTION_DISPENSED_ROUTING_KEY = "prescription.dispensed";
    public static final String PRESCRIPTION_DISPENSED_QUEUE = "prescription.dispensed.queue";

    public static final String PRESCRIPTION_EXCHANGE = "prescription.exchange";
    public static final String PRESCRIPTION_CREATED_ROUTING_KEY = "prescription.created";
    public static final String PRESCRIPTION_CREATED_QUEUE = "prescription.created";

    @Bean
    public TopicExchange billingExchange() {
        return new TopicExchange(BILLING_EXCHANGE);
    }

    @Bean
    public Queue prescriptionDispensedQueue() {
        return QueueBuilder.durable(PRESCRIPTION_DISPENSED_QUEUE).build();
    }

    @Bean
    public Binding bindingPrescriptionDispensed() {
        return BindingBuilder.bind(prescriptionDispensedQueue())
                .to(billingExchange())
                .with(PRESCRIPTION_DISPENSED_ROUTING_KEY);
    }

    @Bean
    public TopicExchange prescriptionExchange() {
        return new TopicExchange(PRESCRIPTION_EXCHANGE);
    }

    @Bean
    public Queue prescriptionCreatedQueue() {
        return QueueBuilder.durable(PRESCRIPTION_CREATED_QUEUE).build();
    }

    @Bean
    public Binding bindingPrescriptionCreated() {
        return BindingBuilder.bind(prescriptionCreatedQueue())
                .to(prescriptionExchange())
                .with(PRESCRIPTION_CREATED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
