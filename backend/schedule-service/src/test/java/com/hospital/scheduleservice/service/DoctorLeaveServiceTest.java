package com.hospital.scheduleservice.service;

import com.hospital.scheduleservice.client.IdentityClient;
import com.hospital.scheduleservice.domain.DoctorLeave;
import com.hospital.scheduleservice.dto.DoctorLeaveRequest;
import com.hospital.scheduleservice.dto.StaffResponse;
import com.hospital.scheduleservice.exception.ResourceNotFoundException;
import com.hospital.scheduleservice.exception.ScheduleConflictException;
import com.hospital.scheduleservice.repository.DoctorLeaveRepository;
import com.hospital.scheduleservice.repository.DoctorScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorLeaveServiceTest {

    @Mock
    private DoctorLeaveRepository doctorLeaveRepository;

    @Mock
    private DoctorScheduleRepository doctorScheduleRepository;

    @Mock
    private IdentityClient identityClient;

    @InjectMocks
    private DoctorLeaveService doctorLeaveService;

    private DoctorLeaveRequest request;
    private DoctorLeave leave;

    @BeforeEach
    void setUp() {
        request = DoctorLeaveRequest.builder()
                .doctorId(1L)
                .leaveDate(LocalDate.now().plusDays(2))
                .reason("Vacation")
                .build();

        leave = DoctorLeave.builder()
                .id(200L)
                .doctorId(1L)
                .leaveDate(LocalDate.now().plusDays(2))
                .reason("Vacation")
                .build();
    }

    @Test
    void createLeave_Success() {
        when(identityClient.getStaffById(1L)).thenReturn(new StaffResponse());
        when(doctorLeaveRepository.existsByDoctorIdAndLeaveDate(1L, request.getLeaveDate())).thenReturn(false);
        when(doctorLeaveRepository.save(any(DoctorLeave.class))).thenReturn(leave);

        DoctorLeave result = doctorLeaveService.createLeave(request);

        assertNotNull(result);
        assertEquals(200L, result.getId());
        verify(doctorScheduleRepository, times(1))
                .updateActiveByDoctorIdAndWorkDate(1L, request.getLeaveDate(), false);
        verify(doctorLeaveRepository, times(1)).save(any(DoctorLeave.class));
    }

    @Test
    void createLeave_DoctorNotFound() {
        when(identityClient.getStaffById(1L)).thenThrow(new RuntimeException("Not Found"));

        assertThrows(ResourceNotFoundException.class, () -> doctorLeaveService.createLeave(request));
        verify(doctorLeaveRepository, never()).save(any());
        verify(doctorScheduleRepository, never()).updateActiveByDoctorIdAndWorkDate(any(), any(), anyBoolean());
    }

    @Test
    void createLeave_AlreadyExists() {
        when(identityClient.getStaffById(1L)).thenReturn(new StaffResponse());
        when(doctorLeaveRepository.existsByDoctorIdAndLeaveDate(1L, request.getLeaveDate())).thenReturn(true);

        assertThrows(ScheduleConflictException.class, () -> doctorLeaveService.createLeave(request));
        verify(doctorLeaveRepository, never()).save(any());
    }

    @Test
    void deleteLeave_Success() {
        when(doctorLeaveRepository.findById(200L)).thenReturn(Optional.of(leave));

        doctorLeaveService.deleteLeave(200L);

        verify(doctorLeaveRepository, times(1)).delete(leave);
        verify(doctorScheduleRepository, times(1))
                .updateActiveByDoctorIdAndWorkDate(1L, leave.getLeaveDate(), true);
    }
}
