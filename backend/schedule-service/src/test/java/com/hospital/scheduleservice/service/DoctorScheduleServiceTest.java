package com.hospital.scheduleservice.service;

import com.hospital.scheduleservice.client.IdentityClient;
import com.hospital.scheduleservice.domain.DoctorSchedule;
import com.hospital.scheduleservice.dto.DoctorScheduleRequest;
import com.hospital.scheduleservice.dto.StaffResponse;
import com.hospital.scheduleservice.dto.TimeSlotResponse;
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
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DoctorScheduleServiceTest {

    @Mock
    private DoctorScheduleRepository doctorScheduleRepository;

    @Mock
    private DoctorLeaveRepository doctorLeaveRepository;

    @Mock
    private IdentityClient identityClient;

    @InjectMocks
    private DoctorScheduleService doctorScheduleService;

    private DoctorScheduleRequest request;
    private DoctorSchedule schedule;

    @BeforeEach
    void setUp() {
        request = DoctorScheduleRequest.builder()
                .doctorId(1L)
                .roomId(101L)
                .workDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(12, 0))
                .maxPatients(10)
                .build();

        schedule = DoctorSchedule.builder()
                .id(100L)
                .doctorId(1L)
                .roomId(101L)
                .workDate(LocalDate.now().plusDays(1))
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(12, 0))
                .maxPatients(10)
                .active(true)
                .build();
    }

    @Test
    void createSchedule_Success() {
        when(identityClient.getStaffById(1L)).thenReturn(new StaffResponse());
        when(doctorLeaveRepository.existsByDoctorIdAndLeaveDate(1L, request.getWorkDate())).thenReturn(false);
        when(doctorScheduleRepository.existsOverlappingSchedule(
                eq(1L), eq(request.getWorkDate()), eq(request.getStartTime()), eq(request.getEndTime()), eq(null)
        )).thenReturn(false);
        when(doctorScheduleRepository.save(any(DoctorSchedule.class))).thenReturn(schedule);

        DoctorSchedule result = doctorScheduleService.createSchedule(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        verify(doctorScheduleRepository, times(1)).save(any(DoctorSchedule.class));
    }

    @Test
    void createSchedule_DoctorNotFound() {
        when(identityClient.getStaffById(1L)).thenThrow(new RuntimeException("Not Found"));

        assertThrows(ResourceNotFoundException.class, () -> doctorScheduleService.createSchedule(request));
        verify(doctorScheduleRepository, never()).save(any());
    }

    @Test
    void createSchedule_Conflict_Leave() {
        when(identityClient.getStaffById(1L)).thenReturn(new StaffResponse());
        when(doctorLeaveRepository.existsByDoctorIdAndLeaveDate(1L, request.getWorkDate())).thenReturn(true);

        assertThrows(ScheduleConflictException.class, () -> doctorScheduleService.createSchedule(request));
        verify(doctorScheduleRepository, never()).save(any());
    }

    @Test
    void createSchedule_Conflict_Overlap() {
        when(identityClient.getStaffById(1L)).thenReturn(new StaffResponse());
        when(doctorLeaveRepository.existsByDoctorIdAndLeaveDate(1L, request.getWorkDate())).thenReturn(false);
        when(doctorScheduleRepository.existsOverlappingSchedule(
                eq(1L), eq(request.getWorkDate()), eq(request.getStartTime()), eq(request.getEndTime()), eq(null)
        )).thenReturn(true);

        assertThrows(ScheduleConflictException.class, () -> doctorScheduleService.createSchedule(request));
        verify(doctorScheduleRepository, never()).save(any());
    }

    @Test
    void getAvailableSlots_Success() {
        when(doctorScheduleRepository.findByDoctorIdAndWorkDate(1L, schedule.getWorkDate()))
                .thenReturn(Collections.singletonList(schedule));

        List<TimeSlotResponse> slots = doctorScheduleService.getAvailableSlots(1L, schedule.getWorkDate());

        assertNotNull(slots);
        // From 8:00 to 12:00 (4 hours), 30 minutes each => 8 slots
        assertEquals(8, slots.size());
        assertEquals(LocalTime.of(8, 0), slots.get(0).getStartTime());
        assertEquals(LocalTime.of(8, 30), slots.get(0).getEndTime());
        assertEquals(LocalTime.of(11, 30), slots.get(7).getStartTime());
        assertEquals(LocalTime.of(12, 0), slots.get(7).getEndTime());
    }
}
