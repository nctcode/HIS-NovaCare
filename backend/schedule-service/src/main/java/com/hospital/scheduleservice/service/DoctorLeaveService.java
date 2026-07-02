package com.hospital.scheduleservice.service;

import com.hospital.scheduleservice.client.IdentityClient;
import com.hospital.scheduleservice.domain.DoctorLeave;
import com.hospital.scheduleservice.dto.DoctorLeaveRequest;
import com.hospital.scheduleservice.exception.ResourceNotFoundException;
import com.hospital.scheduleservice.exception.ScheduleConflictException;
import com.hospital.scheduleservice.repository.DoctorLeaveRepository;
import com.hospital.scheduleservice.repository.DoctorScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorLeaveService {

    private final DoctorLeaveRepository doctorLeaveRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final IdentityClient identityClient;

    @Transactional(readOnly = true)
    public List<DoctorLeave> getLeavesByDoctorAndDateRange(Long doctorId, LocalDate from, LocalDate to) {
        log.info("Fetching leaves for doctor ID: {} from {} to {}", doctorId, from, to);
        return doctorLeaveRepository.findByDoctorIdAndLeaveDateBetween(doctorId, from, to);
    }

    @Transactional(readOnly = true)
    public List<DoctorLeave> getAllLeaves() {
        log.info("Fetching all doctor leaves");
        return doctorLeaveRepository.findAll();
    }

    @Transactional(readOnly = true)
    public DoctorLeave getLeaveById(Long id) {
        log.info("Fetching leave by ID: {}", id);
        return doctorLeaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor leave not found with ID: " + id));
    }

    @Transactional
    public DoctorLeave createLeave(DoctorLeaveRequest request) {
        log.info("Creating leave for doctor ID: {} on date: {}", request.getDoctorId(), request.getLeaveDate());
        
        validateDoctorExists(request.getDoctorId());

        boolean leaveExists = doctorLeaveRepository.existsByDoctorIdAndLeaveDate(request.getDoctorId(), request.getLeaveDate());
        if (leaveExists) {
            throw new ScheduleConflictException("Leave record already exists for doctor on " + request.getLeaveDate());
        }

        DoctorLeave leave = DoctorLeave.builder()
                .doctorId(request.getDoctorId())
                .leaveDate(request.getLeaveDate())
                .reason(request.getReason())
                .build();

        DoctorLeave savedLeave = doctorLeaveRepository.save(leave);

        // Deactivate all schedules for the doctor on this date
        doctorScheduleRepository.updateActiveByDoctorIdAndWorkDate(request.getDoctorId(), request.getLeaveDate(), false);
        log.info("Deactivated schedules for doctor ID: {} on date: {}", request.getDoctorId(), request.getLeaveDate());

        return savedLeave;
    }

    @Transactional
    public void deleteLeave(Long id) {
        log.info("Deleting leave ID: {}", id);
        DoctorLeave leave = getLeaveById(id);

        doctorLeaveRepository.delete(leave);

        // Reactivate schedules for the doctor on this date
        doctorScheduleRepository.updateActiveByDoctorIdAndWorkDate(leave.getDoctorId(), leave.getLeaveDate(), true);
        log.info("Reactivated schedules for doctor ID: {} on date: {}", leave.getDoctorId(), leave.getLeaveDate());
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
