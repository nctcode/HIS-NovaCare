package com.hospital.emrservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EMR_EXCHANGE = "emr.exchange";
    public static final String ENCOUNTER_STARTED_QUEUE = "encounter.started.queue";
    public static final String ENCOUNTER_COMPLETED_QUEUE = "encounter.completed.queue";
    public static final String ENCOUNTER_STARTED_KEY = "encounter.started";
    public static final String ENCOUNTER_COMPLETED_KEY = "encounter.completed";

    @Bean
    public TopicExchange emrExchange() {
        return new TopicExchange(EMR_EXCHANGE);
    }

    @Bean
    public Queue encounterStartedQueue() {
        return QueueBuilder.durable(ENCOUNTER_STARTED_QUEUE).build();
    }

    @Bean
    public Queue encounterCompletedQueue() {
        return QueueBuilder.durable(ENCOUNTER_COMPLETED_QUEUE).build();
    }

    @Bean
    public Binding encounterStartedBinding(Queue encounterStartedQueue, TopicExchange emrExchange) {
        return BindingBuilder.bind(encounterStartedQueue).to(emrExchange).with(ENCOUNTER_STARTED_KEY);
    }

    @Bean
    public Binding encounterCompletedBinding(Queue encounterCompletedQueue, TopicExchange emrExchange) {
        return BindingBuilder.bind(encounterCompletedQueue).to(emrExchange).with(ENCOUNTER_COMPLETED_KEY);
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
