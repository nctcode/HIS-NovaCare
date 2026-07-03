package com.hospital.risservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String RIS_EXCHANGE = "ris.exchange";
    public static final String EMR_EXCHANGE = "emr.exchange";

    public static final String ENCOUNTER_COMPLETED_QUEUE = "ris.encounter.completed";

    public static final String ENCOUNTER_COMPLETED_KEY = "encounter.completed";
    public static final String RIS_ORDER_CREATED_KEY = "ris.order.created";
    public static final String RIS_RESULT_READY_KEY = "ris.result.ready";

    @Bean
    public TopicExchange risExchange() {
        return new TopicExchange(RIS_EXCHANGE);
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
