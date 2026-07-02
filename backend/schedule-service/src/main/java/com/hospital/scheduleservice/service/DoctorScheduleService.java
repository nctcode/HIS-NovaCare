package com.hospital.scheduleservice.service;

import com.hospital.scheduleservice.client.IdentityClient;
import com.hospital.scheduleservice.domain.DoctorSchedule;
import com.hospital.scheduleservice.dto.DoctorScheduleRequest;
import com.hospital.scheduleservice.dto.TimeSlotResponse;
import com.hospital.scheduleservice.exception.ResourceNotFoundException;
import com.hospital.scheduleservice.exception.ScheduleConflictException;
import com.hospital.scheduleservice.repository.DoctorLeaveRepository;
import com.hospital.scheduleservice.repository.DoctorScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorScheduleService {

    private final DoctorScheduleRepository doctorScheduleRepository;
    private final DoctorLeaveRepository doctorLeaveRepository;
    private final IdentityClient identityClient;

    @Transactional(readOnly = true)
    public List<DoctorSchedule> getSchedulesByDoctorAndDateRange(Long doctorId, LocalDate from, LocalDate to) {
        log.info("Fetching schedules for doctor ID: {} from {} to {}", doctorId, from, to);
        return doctorScheduleRepository.findByDoctorIdAndWorkDateBetween(doctorId, from, to);
    }

    @Transactional(readOnly = true)
    public List<DoctorSchedule> getSchedulesByDate(LocalDate date) {
        log.info("Fetching all schedules for date: {}", date);
        return doctorScheduleRepository.findByWorkDate(date);
    }

    @Transactional(readOnly = true)
    public DoctorSchedule getScheduleById(Long id) {
        log.info("Fetching schedule by ID: {}", id);
        return doctorScheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor schedule not found with ID: " + id));
    }

    @Transactional
    public DoctorSchedule createSchedule(DoctorScheduleRequest request) {
        log.info("Creating schedule for doctor ID: {} on date: {}", request.getDoctorId(), request.getWorkDate());
        
        validateRequest(request);
        validateDoctorExists(request.getDoctorId());
        
        // Check if doctor has a leave on the work date
        boolean hasLeave = doctorLeaveRepository.existsByDoctorIdAndLeaveDate(request.getDoctorId(), request.getWorkDate());
        if (hasLeave) {
            throw new ScheduleConflictException("Cannot create schedule. Doctor is on leave on " + request.getWorkDate());
        }

        // Check for overlap
        boolean hasOverlap = doctorScheduleRepository.existsOverlappingSchedule(
                request.getDoctorId(), request.getWorkDate(), request.getStartTime(), request.getEndTime(), null
        );
        if (hasOverlap) {
            throw new ScheduleConflictException("Cannot create schedule. Overlapping schedule exists for doctor on " + request.getWorkDate());
        }

        DoctorSchedule schedule = DoctorSchedule.builder()
                .doctorId(request.getDoctorId())
                .roomId(request.getRoomId())
                .workDate(request.getWorkDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .maxPatients(request.getMaxPatients() != null ? request.getMaxPatients() : 20)
                .active(true)
                .build();

        return doctorScheduleRepository.save(schedule);
    }

    @Transactional
    public DoctorSchedule updateSchedule(Long id, DoctorScheduleRequest request) {
        log.info("Updating schedule ID: {}", id);
        
        DoctorSchedule schedule = getScheduleById(id);
        
        validateRequest(request);
        validateDoctorExists(request.getDoctorId());

        // Check if doctor has a leave on the work date
        boolean hasLeave = doctorLeaveRepository.existsByDoctorIdAndLeaveDate(request.getDoctorId(), request.getWorkDate());
        if (hasLeave) {
            throw new ScheduleConflictException("Cannot update schedule. Doctor is on leave on " + request.getWorkDate());
        }

        // Check for overlap, excluding this schedule ID
        boolean hasOverlap = doctorScheduleRepository.existsOverlappingSchedule(
                request.getDoctorId(), request.getWorkDate(), request.getStartTime(), request.getEndTime(), id
        );
        if (hasOverlap) {
            throw new ScheduleConflictException("Cannot update schedule. Overlapping schedule exists for doctor on " + request.getWorkDate());
        }

        schedule.setDoctorId(request.getDoctorId());
        schedule.setRoomId(request.getRoomId());
        schedule.setWorkDate(request.getWorkDate());
        schedule.setStartTime(request.getStartTime());
        schedule.setEndTime(request.getEndTime());
        if (request.getMaxPatients() != null) {
            schedule.setMaxPatients(request.getMaxPatients());
        }

        return doctorScheduleRepository.save(schedule);
    }

    @Transactional
    public void deleteSchedule(Long id) {
        log.info("Deleting schedule ID: {}", id);
        DoctorSchedule schedule = getScheduleById(id);
        doctorScheduleRepository.delete(schedule);
    }

    @Transactional(readOnly = true)
    public List<TimeSlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        log.info("Generating available slots for doctor ID: {} on date: {}", doctorId, date);
        
        List<DoctorSchedule> schedules = doctorScheduleRepository.findByDoctorIdAndWorkDate(doctorId, date);
        List<TimeSlotResponse> slots = new ArrayList<>();

        for (DoctorSchedule schedule : schedules) {
            if (!schedule.getActive()) {
                continue;
            }
            LocalTime current = schedule.getStartTime();
            while (current.plusMinutes(30).isBefore(schedule.getEndTime()) || current.plusMinutes(30).equals(schedule.getEndTime())) {
                slots.add(TimeSlotResponse.builder()
                        .scheduleId(schedule.getId())
                        .startTime(current)
                        .endTime(current.plusMinutes(30))
                        .maxPatients(schedule.getMaxPatients())
                        .available(true)
                        .build());
                current = current.plusMinutes(30);
            }
        }
        return slots;
    }

    private void validateRequest(DoctorScheduleRequest request) {
        if (request.getStartTime().isAfter(request.getEndTime()) || request.getStartTime().equals(request.getEndTime())) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
    }

    private void validateDoctorExists(Long doctorId) {
        try {
            identityClient.getStaffById(doctorId);
        } catch (Exception e) {
            log.error("Failed to verify doctor existence in Identity Service: {}", e.getMessage());
            throw new ResourceNotFoundException("Doctor with ID " + doctorId + " not found in Identity Service");
        }
    }
}
