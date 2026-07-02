package com.hospital.appointmentservice.service;

import com.hospital.appointmentservice.dto.AppointmentRequest;
import com.hospital.appointmentservice.dto.AppointmentResponse;
import com.hospital.appointmentservice.domain.AppointmentStatus;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    AppointmentResponse createAppointment(AppointmentRequest request, String currentUsername, Long currentProfileId);

    AppointmentResponse getById(Long id);

    List<AppointmentResponse> getByPatientId(Long patientId);

    List<AppointmentResponse> getByDoctorAndDate(Long doctorId, LocalDate date);

    List<AppointmentResponse> getByDate(LocalDate date);

    AppointmentResponse updateStatus(Long id, AppointmentStatus newStatus, String currentUsername, Long currentProfileId);

    void cancelAppointment(Long id, String currentUsername, Long currentProfileId, List<String> roles);

    /** Auto-mark CONFIRMED appointments with past dates as NO_SHOW */
    void autoMarkNoShow();
}
