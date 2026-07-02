package com.hospital.queueservice.service;

import com.hospital.queueservice.client.AppointmentServiceClient;
import com.hospital.queueservice.client.IdentityServiceClient;
import com.hospital.queueservice.client.PatientServiceClient;
import com.hospital.queueservice.domain.QueueStatus;
import com.hospital.queueservice.domain.QueueTicket;
import com.hospital.queueservice.dto.*;
import com.hospital.queueservice.exception.*;
import com.hospital.queueservice.repository.QueueTicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("QueueService Unit Tests")
class QueueServiceTest {

    @Mock private QueueTicketRepository queueTicketRepository;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private AppointmentServiceClient appointmentServiceClient;
    @Mock private IdentityServiceClient identityServiceClient;
    @Mock private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private QueueServiceImpl queueService;

    private PatientSummaryDto mockPatient;
    private AppointmentResponse mockAppointment;
    private StaffSummaryDto mockDoctor;
    private QueueTicket mockTicket;

    @BeforeEach
    void setUp() {
        mockPatient = new PatientSummaryDto();
        mockPatient.setId(1L);
        mockPatient.setFullName("Nguyễn Văn A");
        mockPatient.setDateOfBirth("1995-01-01");
        mockPatient.setEmergency(false);

        mockAppointment = new AppointmentResponse();
        mockAppointment.setId(100L);
        mockAppointment.setPatientId(1L);
        mockAppointment.setDoctorId(10L);
        mockAppointment.setStatus("CHECKED_IN");
        mockAppointment.setReason("Khám sức khỏe");

        mockDoctor = new StaffSummaryDto();
        mockDoctor.setId(10L);
        mockDoctor.setFullName("BS. Nguyễn Văn An");
        mockDoctor.setSpecialty("Nội khoa");

        mockTicket = QueueTicket.builder()
                .id(1L)
                .ticketNumber("Q-20260701-00001")
                .appointmentId(100L)
                .patientId(1L)
                .doctorId(10L)
                .priority(3)
                .queueStatus(QueueStatus.WAITING)
                .build();
    }

    // =====================================================================
    @Nested
    @DisplayName("createTicket")
    class CreateTicketTests {

        @Test
        @DisplayName("Tạo ticket thành công với độ ưu tiên 3 (có lịch hẹn trước)")
        void createTicket_appointmentBased_success() {
            when(queueTicketRepository.existsByAppointmentId(100L)).thenReturn(false);
            when(appointmentServiceClient.getAppointmentById(100L)).thenReturn(mockAppointment);
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(queueTicketRepository.findTopTicketByPrefix(anyString())).thenReturn(Optional.empty());
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.createTicket(100L);

            assertThat(response).isNotNull();
            assertThat(response.getTicketNumber()).startsWith("Q-");
            assertThat(response.getPriority()).isEqualTo(3);
            assertThat(response.getQueueStatus()).isEqualTo(QueueStatus.WAITING);
            verify(messagingTemplate).convertAndSend(eq("/topic/queue/10"), any(QueueUpdateMessage.class));
        }

        @Test
        @DisplayName("Tạo ticket khẩn cấp độ ưu tiên 1 (Cấp cứu)")
        void createTicket_emergency_success() {
            mockPatient.setEmergency(true);
            mockTicket.setPriority(1);

            when(queueTicketRepository.existsByAppointmentId(100L)).thenReturn(false);
            when(appointmentServiceClient.getAppointmentById(100L)).thenReturn(mockAppointment);
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(queueTicketRepository.findTopTicketByPrefix(anyString())).thenReturn(Optional.empty());
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.createTicket(100L);
            assertThat(response.getPriority()).isEqualTo(1);
        }

        @Test
        @DisplayName("Tạo ticket ưu tiên độ ưu tiên 2 (Người già > 80 tuổi)")
        void createTicket_elderly_success() {
            mockPatient.setDateOfBirth("1930-01-01"); // Age > 80
            mockTicket.setPriority(2);

            when(queueTicketRepository.existsByAppointmentId(100L)).thenReturn(false);
            when(appointmentServiceClient.getAppointmentById(100L)).thenReturn(mockAppointment);
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(queueTicketRepository.findTopTicketByPrefix(anyString())).thenReturn(Optional.empty());
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.createTicket(100L);
            assertThat(response.getPriority()).isEqualTo(2);
        }

        @Test
        @DisplayName("Lịch hẹn chưa check-in → InvalidAppointmentStatusException")
        void createTicket_notCheckedIn_throwsException() {
            mockAppointment.setStatus("PENDING");
            when(queueTicketRepository.existsByAppointmentId(100L)).thenReturn(false);
            when(appointmentServiceClient.getAppointmentById(100L)).thenReturn(mockAppointment);

            assertThatThrownBy(() -> queueService.createTicket(100L))
                    .isInstanceOf(InvalidAppointmentStatusException.class);
        }

        @Test
        @DisplayName("Ticket đã tồn tại → DuplicateTicketException")
        void createTicket_duplicate_throwsException() {
            when(queueTicketRepository.existsByAppointmentId(100L)).thenReturn(true);

            assertThatThrownBy(() -> queueService.createTicket(100L))
                    .isInstanceOf(DuplicateTicketException.class);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("callNext")
    class CallNextTests {

        @Test
        @DisplayName("Gọi số tiếp theo thành công")
        void callNext_success() {
            when(queueTicketRepository.findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                    eq(10L), anyList())).thenReturn(List.of(mockTicket));
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);

            QueueTicketResponse response = queueService.callNext(10L);

            assertThat(response).isNotNull();
            assertThat(mockTicket.getQueueStatus()).isEqualTo(QueueStatus.CALLED);
            assertThat(mockTicket.getCalledTime()).isNotNull();
        }

        @Test
        @DisplayName("Không có ai đang chờ → NoWaitingTicketException")
        void callNext_emptyQueue_throwsException() {
            when(queueTicketRepository.findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
                    eq(10L), anyList())).thenReturn(List.of());

            assertThatThrownBy(() -> queueService.callNext(10L))
                    .isInstanceOf(NoWaitingTicketException.class);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("Exam workflow status change")
    class StatusWorkflowTests {

        @Test
        @DisplayName("Bắt đầu khám thành công (CALLED → IN_PROGRESS)")
        void startExam_success() {
            mockTicket.setQueueStatus(QueueStatus.CALLED);
            when(queueTicketRepository.findById(1L)).thenReturn(Optional.of(mockTicket));
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.startExam(10L, 1L);

            assertThat(mockTicket.getQueueStatus()).isEqualTo(QueueStatus.IN_PROGRESS);
        }

        @Test
        @DisplayName("Khám hoàn thành thành công (IN_PROGRESS → COMPLETED)")
        void completeTicket_success() {
            mockTicket.setQueueStatus(QueueStatus.IN_PROGRESS);
            when(queueTicketRepository.findById(1L)).thenReturn(Optional.of(mockTicket));
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.completeTicket(10L, 1L);

            assertThat(mockTicket.getQueueStatus()).isEqualTo(QueueStatus.COMPLETED);
            assertThat(mockTicket.getCompletedTime()).isNotNull();
        }

        @Test
        @DisplayName("Bỏ qua lượt khám thành công (WAITING → SKIPPED)")
        void skipTicket_success() {
            mockTicket.setQueueStatus(QueueStatus.WAITING);
            when(queueTicketRepository.findById(1L)).thenReturn(Optional.of(mockTicket));
            when(queueTicketRepository.save(any(QueueTicket.class))).thenReturn(mockTicket);

            QueueTicketResponse response = queueService.skipTicket(10L, 1L);

            assertThat(mockTicket.getQueueStatus()).isEqualTo(QueueStatus.SKIPPED);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("Scheduler auto skip")
    class SchedulerTests {

        @Test
        @DisplayName("Tự động skip ticket quá 10 phút")
        void autoSkip_success() {
            mockTicket.setQueueStatus(QueueStatus.CALLED);
            mockTicket.setCalledTime(LocalDateTime.now().minusMinutes(11));

            when(queueTicketRepository.findByQueueStatusAndCalledTimeBefore(
                    eq(QueueStatus.CALLED), any(LocalDateTime.class))).thenReturn(List.of(mockTicket));

            queueService.autoSkipExpiredCalledTickets();

            assertThat(mockTicket.getQueueStatus()).isEqualTo(QueueStatus.SKIPPED);
            verify(queueTicketRepository).save(mockTicket);
        }
    }
}
