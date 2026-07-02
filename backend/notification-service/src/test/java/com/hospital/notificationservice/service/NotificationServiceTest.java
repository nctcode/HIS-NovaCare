package com.hospital.notificationservice.service;

import com.hospital.notificationservice.client.IdentityServiceClient;
import com.hospital.notificationservice.client.PatientServiceClient;
import com.hospital.notificationservice.domain.*;
import com.hospital.notificationservice.dto.PatientDto;
import com.hospital.notificationservice.dto.SendNotificationRequest;
import com.hospital.notificationservice.repository.NotificationRepository;
import com.hospital.notificationservice.repository.NotificationTemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private NotificationTemplateRepository templateRepository;

    @Mock
    private PatientServiceClient patientServiceClient;

    @Mock
    private IdentityServiceClient identityServiceClient;

    @Mock
    private EmailService emailService;

    @Mock
    private SmsService smsService;

    @Mock
    private InAppService inAppService;

    @InjectMocks
    private NotificationService notificationService;

    @BeforeEach
    public void setup() {
        ReflectionTestUtils.setField(notificationService, "notificationPrefix", "NOT");
    }

    @Test
    public void testSendNotificationEmailSuccess() {
        // Arrange
        SendNotificationRequest request = SendNotificationRequest.builder()
                .recipientId(1L)
                .recipientType("PATIENT")
                .channel(NotificationChannel.EMAIL)
                .type(NotificationType.APPOINTMENT_CONFIRMATION)
                .subject("Test Subject")
                .content("Test Content")
                .build();

        PatientDto patient = PatientDto.builder()
                .id(1L)
                .email("patient@example.com")
                .phone("0987654321")
                .fullName("Nguyen Van A")
                .build();

        when(patientServiceClient.getPatientById(1L)).thenReturn(patient);
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            n.setId(100L);
            return n;
        });

        // Act
        var response = notificationService.sendNotification(request);

        // Assert
        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("SENT", response.getStatus());
        verify(emailService).sendEmail("patient@example.com", "Test Subject", "Test Content");
        verify(notificationRepository, times(2)).save(any(Notification.class));
    }

    @Test
    public void testSendFromTemplateSuccess() {
        // Arrange
        NotificationTemplate template = NotificationTemplate.builder()
                .templateCode("TEST_TEMPLATE")
                .name("Test Template Name")
                .channel(NotificationChannel.EMAIL)
                .subjectTemplate("Xac nhan ${patientName}")
                .bodyTemplate("Hello ${patientName}, your doctor is ${doctorName}.")
                .active(true)
                .build();

        PatientDto patient = PatientDto.builder()
                .id(1L)
                .email("patient@example.com")
                .build();

        when(templateRepository.findByTemplateCodeAndActiveTrue("TEST_TEMPLATE")).thenReturn(Optional.of(template));
        when(patientServiceClient.getPatientById(1L)).thenReturn(patient);
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            n.setId(200L);
            return n;
        });

        Map<String, Object> variables = new HashMap<>();
        variables.put("patientName", "Nguyen Van A");
        variables.put("doctorName", "BS. Tran Van B");

        // Act
        notificationService.sendFromTemplate("TEST_TEMPLATE", variables, 1L, "PATIENT");

        // Assert
        verify(emailService).sendEmail("patient@example.com", "Xac nhan Nguyen Van A", "Hello Nguyen Van A, your doctor is BS. Tran Van B.");
    }
}
