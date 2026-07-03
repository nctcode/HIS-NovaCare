package com.hospital.labservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchanges
    public static final String LAB_EXCHANGE = "lab.exchange";
    public static final String EMR_EXCHANGE = "emr.exchange";

    // Queues
    public static final String ENCOUNTER_COMPLETED_QUEUE = "lab.encounter.completed";

    // Routing Keys
    public static final String ENCOUNTER_COMPLETED_KEY = "encounter.completed";
    public static final String LAB_ORDER_CREATED_KEY = "lab.order.created";
    public static final String LAB_RESULT_READY_KEY = "lab.result.ready";

    @Bean
    public TopicExchange labExchange() {
        return new TopicExchange(LAB_EXCHANGE);
    }

    @Bean
    public TopicExchange emrExchange() {
        return new TopicExchange(EMR_EXCHANGE);
    }

    @Bean
    public Queue encounterCompletedQueue() {
        return QueueBuilder.durable(ENCOUNTER_COMPLETED_QUEUE).build();
    }

    @Bean
    public Binding bindingEncounterCompleted(Queue encounterCompletedQueue, TopicExchange emrExchange) {
        return BindingBuilder.bind(encounterCompletedQueue).to(emrExchange).with(ENCOUNTER_COMPLETED_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
