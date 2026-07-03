package com.hospital.billingservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String BILLING_EXCHANGE = "billing.exchange";
    public static final String INVOICE_CREATED_ROUTING_KEY = "invoice.created";
    public static final String PAYMENT_RECEIVED_ROUTING_KEY = "payment.received";

    public static final String EMR_EXCHANGE = "emr.exchange";
    public static final String ENCOUNTER_COMPLETED_ROUTING_KEY = "encounter.completed";
    public static final String BILLING_ENCOUNTER_COMPLETED_QUEUE = "billing.encounter.completed.queue";

    public static final String BILLING_PRESCRIPTION_DISPENSED_QUEUE = "billing.prescription.dispensed.queue";
    public static final String PRESCRIPTION_DISPENSED_ROUTING_KEY = "prescription.dispensed";

    public static final String LAB_EXCHANGE = "lab.exchange";
    public static final String LAB_RESULT_READY_ROUTING_KEY = "lab.result.ready";
    public static final String BILLING_LAB_RESULT_READY_QUEUE = "billing.lab.result.ready.queue";

    @Bean
    public TopicExchange billingExchange() {
        return new TopicExchange(BILLING_EXCHANGE);
    }

    @Bean
    public TopicExchange emrExchange() {
        return new TopicExchange(EMR_EXCHANGE);
    }

    // Queue for EMR Encounter Completed
    @Bean
    public Queue billingEncounterCompletedQueue() {
        return QueueBuilder.durable(BILLING_ENCOUNTER_COMPLETED_QUEUE).build();
    }

    // Binding for EMR Encounter Completed
    @Bean
    public Binding bindingEncounterCompleted() {
        return BindingBuilder.bind(billingEncounterCompletedQueue())
                .to(emrExchange())
                .with(ENCOUNTER_COMPLETED_ROUTING_KEY);
    }

    // Queue for Pharmacy Prescription Dispensed
    @Bean
    public Queue billingPrescriptionDispensedQueue() {
        return QueueBuilder.durable(BILLING_PRESCRIPTION_DISPENSED_QUEUE).build();
    }

    // Binding for Pharmacy Prescription Dispensed
    @Bean
    public Binding bindingPrescriptionDispensed() {
        return BindingBuilder.bind(billingPrescriptionDispensedQueue())
                .to(billingExchange())
                .with(PRESCRIPTION_DISPENSED_ROUTING_KEY);
    }

    @Bean
    public TopicExchange labExchange() {
        return new TopicExchange(LAB_EXCHANGE);
    }

    @Bean
    public Queue billingLabResultReadyQueue() {
        return QueueBuilder.durable(BILLING_LAB_RESULT_READY_QUEUE).build();
    }

    @Bean
    public Binding bindingLabResultReady() {
        return BindingBuilder.bind(billingLabResultReadyQueue())
                .to(labExchange())
                .with(LAB_RESULT_READY_ROUTING_KEY);
    }

    public static final String RIS_EXCHANGE = "ris.exchange";
    public static final String RIS_RESULT_READY_ROUTING_KEY = "ris.result.ready";
    public static final String BILLING_RIS_RESULT_READY_QUEUE = "billing.ris.result.ready.queue";

    @Bean
    public TopicExchange risExchange() {
        return new TopicExchange(RIS_EXCHANGE);
    }

    @Bean
    public Queue billingRisResultReadyQueue() {
        return QueueBuilder.durable(BILLING_RIS_RESULT_READY_QUEUE).build();
    }

    @Bean
    public Binding bindingRisResultReady() {
        return BindingBuilder.bind(billingRisResultReadyQueue())
                .to(risExchange())
                .with(RIS_RESULT_READY_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
