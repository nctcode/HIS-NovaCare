package com.hospital.notificationservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Exchanges
    public static final String APPOINTMENT_EXCHANGE = "appointment.exchange";
    public static final String PRESCRIPTION_EXCHANGE = "prescription.exchange";
    public static final String BILLING_EXCHANGE = "billing.exchange";

    // Queues
    public static final String APPOINTMENT_CREATED_QUEUE = "notification.appointment.created";
    public static final String APPOINTMENT_REMINDER_QUEUE = "notification.appointment.reminder";
    public static final String PRESCRIPTION_DISPENSED_QUEUE = "notification.prescription.dispensed";
    public static final String INVOICE_CREATED_QUEUE = "notification.invoice.created";
    public static final String PAYMENT_RECEIVED_QUEUE = "notification.payment.received";

    // Routing Keys
    public static final String APPOINTMENT_CREATED_KEY = "appointment.created";
    public static final String APPOINTMENT_REMINDER_KEY = "appointment.reminder";
    public static final String PRESCRIPTION_DISPENSED_KEY = "prescription.dispensed";
    public static final String INVOICE_CREATED_KEY = "invoice.created";
    public static final String PAYMENT_RECEIVED_KEY = "payment.received";

    @Bean
    public TopicExchange appointmentExchange() {
        return new TopicExchange(APPOINTMENT_EXCHANGE);
    }

    @Bean
    public TopicExchange prescriptionExchange() {
        return new TopicExchange(PRESCRIPTION_EXCHANGE);
    }

    @Bean
    public TopicExchange billingExchange() {
        return new TopicExchange(BILLING_EXCHANGE);
    }

    // Queues
    @Bean
    public Queue appointmentCreatedQueue() {
        return QueueBuilder.durable(APPOINTMENT_CREATED_QUEUE).build();
    }

    @Bean
    public Queue appointmentReminderQueue() {
        return QueueBuilder.durable(APPOINTMENT_REMINDER_QUEUE).build();
    }

    @Bean
    public Queue prescriptionDispensedQueue() {
        return QueueBuilder.durable(PRESCRIPTION_DISPENSED_QUEUE).build();
    }

    @Bean
    public Queue invoiceCreatedQueue() {
        return QueueBuilder.durable(INVOICE_CREATED_QUEUE).build();
    }

    @Bean
    public Queue paymentReceivedQueue() {
        return QueueBuilder.durable(PAYMENT_RECEIVED_QUEUE).build();
    }

    // Bindings
    @Bean
    public Binding bindingAppointmentCreated(Queue appointmentCreatedQueue, TopicExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentCreatedQueue).to(appointmentExchange).with(APPOINTMENT_CREATED_KEY);
    }

    @Bean
    public Binding bindingAppointmentReminder(Queue appointmentReminderQueue, TopicExchange appointmentExchange) {
        return BindingBuilder.bind(appointmentReminderQueue).to(appointmentExchange).with(APPOINTMENT_REMINDER_KEY);
    }

    @Bean
    public Binding bindingPrescriptionDispensed(Queue prescriptionDispensedQueue, TopicExchange billingExchange) {
        // Note: prescription.dispensed is published to billing.exchange in pharmacy-service, as seen in requirements:
        // "RabbitMQ: Lắng nghe PrescriptionDispensedEvent phát vào billing.exchange (prescription.dispensed)"
        return BindingBuilder.bind(prescriptionDispensedQueue).to(billingExchange).with(PRESCRIPTION_DISPENSED_KEY);
    }

    @Bean
    public Binding bindingInvoiceCreated(Queue invoiceCreatedQueue, TopicExchange billingExchange) {
        return BindingBuilder.bind(invoiceCreatedQueue).to(billingExchange).with(INVOICE_CREATED_KEY);
    }

    @Bean
    public Binding bindingPaymentReceived(Queue paymentReceivedQueue, TopicExchange billingExchange) {
        return BindingBuilder.bind(paymentReceivedQueue).to(billingExchange).with(PAYMENT_RECEIVED_KEY);
    }

    public static final String RIS_EXCHANGE = "ris.exchange";
    public static final String RIS_RESULT_READY_KEY = "ris.result.ready";
    public static final String IMAGING_RESULT_READY_QUEUE = "notification.imaging.result.ready";

    @Bean
    public TopicExchange risExchange() {
        return new TopicExchange(RIS_EXCHANGE);
    }

    @Bean
    public Queue imagingResultReadyQueue() {
        return QueueBuilder.durable(IMAGING_RESULT_READY_QUEUE).build();
    }

    @Bean
    public Binding bindingImagingResultReady(Queue imagingResultReadyQueue, TopicExchange risExchange) {
        return BindingBuilder.bind(imagingResultReadyQueue).to(risExchange).with(RIS_RESULT_READY_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
