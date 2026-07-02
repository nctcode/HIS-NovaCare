package com.hospital.appointmentservice.service;

import com.hospital.appointmentservice.client.IdentityServiceClient;
import com.hospital.appointmentservice.client.PatientServiceClient;
import com.hospital.appointmentservice.client.ScheduleServiceClient;
import com.hospital.appointmentservice.domain.Appointment;
import com.hospital.appointmentservice.domain.AppointmentStatus;
import com.hospital.appointmentservice.dto.*;
import com.hospital.appointmentservice.exception.*;
import com.hospital.appointmentservice.repository.AppointmentRepository;
import com.hospital.appointmentservice.util.AppointmentCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AppointmentService Unit Tests")
class AppointmentServiceTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private AppointmentCodeGenerator codeGenerator;
    @Mock private PatientServiceClient patientServiceClient;
    @Mock private IdentityServiceClient identityServiceClient;
    @Mock private ScheduleServiceClient scheduleServiceClient;
    @Mock private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private AppointmentRequest validRequest;
    private PatientSummaryDto mockPatient;
    private StaffSummaryDto mockDoctor;
    private TimeSlotDto availableSlot;
    private Appointment savedAppointment;

    @BeforeEach
    void setUp() {
        validRequest = new AppointmentRequest();
        validRequest.setPatientId(1L);
        validRequest.setDoctorId(10L);
        validRequest.setAppointmentDate(LocalDate.now().plusDays(1));
        validRequest.setSlotTime(LocalTime.of(9, 0));
        validRequest.setReason("Khám tổng quát");

        mockPatient = new PatientSummaryDto();
        mockPatient.setId(1L);
        mockPatient.setFullName("Nguyễn Văn A");
        mockPatient.setEmail("patient@test.com");
        mockPatient.setPhone("0901234567");

        mockDoctor = new StaffSummaryDto();
        mockDoctor.setId(10L);
        mockDoctor.setFullName("BS. Nguyễn Văn An");
        mockDoctor.setEmail("doctor@test.com");
        mockDoctor.setSpecialty("Nội khoa");

        availableSlot = new TimeSlotDto();
        availableSlot.setScheduleId(100L);
        availableSlot.setStartTime(LocalTime.of(9, 0));
        availableSlot.setEndTime(LocalTime.of(9, 30));
        availableSlot.setMaxPatients(10);
        availableSlot.setAvailable(true);
        availableSlot.setRemaining(5);

        savedAppointment = Appointment.builder()
                .appointmentCode("AP-2026-00001")
                .patientId(1L)
                .doctorId(10L)
                .scheduleId(100L)
                .appointmentDate(LocalDate.now().plusDays(1))
                .slotTime(LocalTime.of(9, 0))
                .reason("Khám tổng quát")
                .status(AppointmentStatus.PENDING)
                .build();
        // Simulate DB-assigned ID
        savedAppointment = Appointment.builder()
                .appointmentCode("AP-2026-00001")
                .patientId(1L).doctorId(10L).scheduleId(100L)
                .appointmentDate(LocalDate.now().plusDays(1))
                .slotTime(LocalTime.of(9, 0))
                .reason("Khám tổng quát")
                .status(AppointmentStatus.PENDING)
                .build();
    }

    // =====================================================================
    @Nested
    @DisplayName("createAppointment")
    class CreateAppointmentTests {

        @Test
        @DisplayName("Tạo lịch hẹn thành công")
        void createAppointment_success() {
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(scheduleServiceClient.getAvailableSlots(10L, validRequest.getAppointmentDate()))
                    .thenReturn(List.of(availableSlot));
            when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusIn(
                    anyLong(), any(), any(), anyList())).thenReturn(false);
            when(codeGenerator.generate()).thenReturn("AP-2026-00001");
            when(appointmentRepository.save(any())).thenReturn(savedAppointment);

            AppointmentResponse response = appointmentService.createAppointment(
                    validRequest, "patient_user", 1L);

            assertThat(response).isNotNull();
            assertThat(response.getAppointmentCode()).isEqualTo("AP-2026-00001");
            assertThat(response.getStatus()).isEqualTo(AppointmentStatus.PENDING);
            assertThat(response.getPatientName()).isEqualTo("Nguyễn Văn A");
            verify(rabbitTemplate).convertAndSend(anyString(), anyString(), any(AppointmentCreatedEvent.class));
        }

        @Test
        @DisplayName("Ngày trong quá khứ → InvalidDateException")
        void createAppointment_pastDate_throwsInvalidDateException() {
            validRequest.setAppointmentDate(LocalDate.now().minusDays(1));

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(InvalidDateException.class)
                    .hasMessageContaining("past");
        }

        @Test
        @DisplayName("Ngày quá 30 ngày → InvalidDateException")
        void createAppointment_dateTooFar_throwsInvalidDateException() {
            validRequest.setAppointmentDate(LocalDate.now().plusDays(31));

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(InvalidDateException.class)
                    .hasMessageContaining("30 days");
        }

        @Test
        @DisplayName("Bệnh nhân không tồn tại → PatientNotFoundException")
        void createAppointment_patientNotFound_throwsException() {
            when(patientServiceClient.getPatientById(1L)).thenReturn(null);

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(PatientNotFoundException.class);
        }

        @Test
        @DisplayName("Không có slot cho ngày đã chọn → SlotNotAvailableException")
        void createAppointment_noSlotsAvailable_throwsException() {
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(scheduleServiceClient.getAvailableSlots(10L, validRequest.getAppointmentDate()))
                    .thenReturn(List.of());

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(SlotNotAvailableException.class);
        }

        @Test
        @DisplayName("Slot đã đầy (remaining=0) → SlotFullException")
        void createAppointment_slotFull_throwsException() {
            availableSlot.setAvailable(false);
            availableSlot.setRemaining(0);
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(scheduleServiceClient.getAvailableSlots(10L, validRequest.getAppointmentDate()))
                    .thenReturn(List.of(availableSlot));

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(SlotFullException.class);
        }

        @Test
        @DisplayName("Bác sĩ đã có lịch cùng giờ → SlotConflictException")
        void createAppointment_slotConflict_throwsException() {
            when(patientServiceClient.getPatientById(1L)).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(10L)).thenReturn(mockDoctor);
            when(scheduleServiceClient.getAvailableSlots(10L, validRequest.getAppointmentDate()))
                    .thenReturn(List.of(availableSlot));
            when(appointmentRepository.existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusIn(
                    anyLong(), any(), any(), anyList())).thenReturn(true);

            assertThatThrownBy(() ->
                    appointmentService.createAppointment(validRequest, "user", 1L))
                    .isInstanceOf(SlotConflictException.class);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("updateStatus")
    class UpdateStatusTests {

        @Test
        @DisplayName("PENDING → CONFIRMED thành công")
        void updateStatus_pendingToConfirmed_success() {
            savedAppointment.setStatus(AppointmentStatus.PENDING);
            when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));
            when(appointmentRepository.save(any())).thenReturn(savedAppointment);
            when(patientServiceClient.getPatientById(anyLong())).thenReturn(mockPatient);
            when(identityServiceClient.getStaffById(anyLong())).thenReturn(mockDoctor);

            AppointmentResponse response = appointmentService.updateStatus(
                    1L, AppointmentStatus.CONFIRMED, "receptionist", 99L);

            assertThat(response).isNotNull();
        }

        @Test
        @DisplayName("COMPLETED → CONFIRMED (không hợp lệ) → InvalidStatusTransitionException")
        void updateStatus_invalidTransition_throwsException() {
            savedAppointment.setStatus(AppointmentStatus.COMPLETED);
            when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));

            assertThatThrownBy(() ->
                    appointmentService.updateStatus(1L, AppointmentStatus.CONFIRMED, "user", 1L))
                    .isInstanceOf(InvalidStatusTransitionException.class);
        }

        @Test
        @DisplayName("Appointment không tồn tại → AppointmentNotFoundException")
        void updateStatus_notFound_throwsException() {
            when(appointmentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() ->
                    appointmentService.updateStatus(99L, AppointmentStatus.CONFIRMED, "user", 1L))
                    .isInstanceOf(AppointmentNotFoundException.class);
        }
    }

    // =====================================================================
    @Nested
    @DisplayName("cancelAppointment")
    class CancelTests {

        @Test
        @DisplayName("Patient hủy lịch của mình thành công")
        void cancel_byPatient_success() {
            savedAppointment.setStatus(AppointmentStatus.PENDING);
            when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));
            when(appointmentRepository.save(any())).thenReturn(savedAppointment);

            assertThatCode(() ->
                    appointmentService.cancelAppointment(1L, "patient_user", 1L, List.of("ROLE_PATIENT")))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("Patient hủy lịch của người khác → UnauthorizedException")
        void cancel_byPatient_otherAppointment_throwsUnauthorized() {
            savedAppointment.setStatus(AppointmentStatus.PENDING);
            when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));

            // patientId=1 but currentProfileId=99 (different patient)
            assertThatThrownBy(() ->
                    appointmentService.cancelAppointment(1L, "other_patient", 99L, List.of("ROLE_PATIENT")))
                    .isInstanceOf(UnauthorizedException.class);
        }

        @Test
        @DisplayName("Hủy lịch đã COMPLETED → InvalidStatusTransitionException")
        void cancel_completedAppointment_throwsException() {
            savedAppointment.setStatus(AppointmentStatus.COMPLETED);
            when(appointmentRepository.findById(1L)).thenReturn(Optional.of(savedAppointment));

            assertThatThrownBy(() ->
                    appointmentService.cancelAppointment(1L, "admin", 99L, List.of("ROLE_ADMIN")))
                    .isInstanceOf(InvalidStatusTransitionException.class);
        }
    }
}
