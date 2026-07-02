package com.hospital.appointmentservice.repository;

import com.hospital.appointmentservice.domain.Appointment;
import com.hospital.appointmentservice.domain.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientIdOrderByAppointmentDateDescSlotTimeDesc(Long patientId);

    List<Appointment> findByDoctorIdAndAppointmentDateOrderBySlotTime(Long doctorId, LocalDate date);

    List<Appointment> findByAppointmentDateOrderByDoctorIdAscSlotTime(LocalDate date);

    List<Appointment> findByDoctorIdAndAppointmentDateBetweenOrderByAppointmentDateAscSlotTime(
            Long doctorId, LocalDate from, LocalDate to);

    boolean existsByDoctorIdAndAppointmentDateAndSlotTimeAndStatusIn(
            Long doctorId, LocalDate date, LocalTime slotTime, List<AppointmentStatus> statuses);

    /**
     * Lấy appointment code lớn nhất theo prefix năm để sinh mã tự động.
     * Ví dụ prefix = "AP-2026-" → tìm code có sequence lớn nhất trong năm 2026.
     */
    @Query("SELECT a.appointmentCode FROM Appointment a WHERE a.appointmentCode LIKE :prefix% ORDER BY a.appointmentCode DESC LIMIT 1")
    Optional<String> findTopCodeByPrefix(@Param("prefix") String prefix);

    List<Appointment> findByStatusAndAppointmentDateBefore(AppointmentStatus status, LocalDate date);
}
