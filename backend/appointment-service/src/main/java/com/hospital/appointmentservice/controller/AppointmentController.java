package com.hospital.appointmentservice.controller;

import com.hospital.appointmentservice.config.AppointmentPrincipal;
import com.hospital.appointmentservice.domain.AppointmentStatus;
import com.hospital.appointmentservice.dto.AppointmentRequest;
import com.hospital.appointmentservice.dto.AppointmentResponse;
import com.hospital.appointmentservice.dto.StatusUpdateRequest;
import com.hospital.appointmentservice.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    // =====================================================================
    // POST / — Create appointment
    // =====================================================================
    @PostMapping
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody AppointmentRequest request,
            Authentication authentication) {

        AppointmentPrincipal principal = (AppointmentPrincipal) authentication.getPrincipal();
        AppointmentResponse response = appointmentService.createAppointment(
                request, principal.getUsername(), principal.getProfileId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // =====================================================================
    // GET /{id} — Get by ID
    // =====================================================================
    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id));
    }

    // =====================================================================
    // GET /patient/{patientId} — Get appointments for a patient
    // =====================================================================
    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'DOCTOR', 'NURSE', 'ADMIN')")
    public ResponseEntity<List<AppointmentResponse>> getByPatientId(
            @PathVariable Long patientId,
            Authentication authentication) {

        AppointmentPrincipal principal = (AppointmentPrincipal) authentication.getPrincipal();
        List<String> roles = getRoles(authentication);

        // PATIENT can only see their own appointments
        boolean isStaff = roles.stream().anyMatch(r ->
                r.contains("RECEPTIONIST") || r.contains("ADMIN") || r.contains("DOCTOR") || r.contains("NURSE"));

        if (!isStaff && !patientId.equals(principal.getProfileId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(appointmentService.getByPatientId(patientId));
    }

    // =====================================================================
    // GET /doctor/{doctorId}?date=YYYY-MM-DD — Get by doctor and date
    // =====================================================================
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("hasAnyRole('DOCTOR', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<List<AppointmentResponse>> getByDoctorAndDate(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication authentication) {

        AppointmentPrincipal principal = (AppointmentPrincipal) authentication.getPrincipal();
        List<String> roles = getRoles(authentication);

        // DOCTOR can only see their own schedule unless ADMIN/RECEPTIONIST
        boolean isAdminOrReception = roles.stream().anyMatch(r ->
                r.contains("RECEPTIONIST") || r.contains("ADMIN"));

        if (!isAdminOrReception && !doctorId.equals(principal.getProfileId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(appointmentService.getByDoctorAndDate(doctorId, date));
    }

    // =====================================================================
    // GET /date?date=YYYY-MM-DD — Get all appointments on a date
    // =====================================================================
    @GetMapping("/date")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN', 'DOCTOR')")
    public ResponseEntity<List<AppointmentResponse>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.getByDate(date));
    }

    // =====================================================================
    // PUT /{id}/status — Update status
    // =====================================================================
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'DOCTOR', 'ADMIN')")
    public ResponseEntity<AppointmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request,
            Authentication authentication) {

        AppointmentPrincipal principal = (AppointmentPrincipal) authentication.getPrincipal();
        AppointmentResponse response = appointmentService.updateStatus(
                id, request.getStatus(), principal.getUsername(), principal.getProfileId());
        return ResponseEntity.ok(response);
    }

    // =====================================================================
    // DELETE /{id} — Cancel appointment
    // =====================================================================
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PATIENT', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<Void> cancelAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        AppointmentPrincipal principal = (AppointmentPrincipal) authentication.getPrincipal();
        List<String> roles = getRoles(authentication);
        appointmentService.cancelAppointment(id, principal.getUsername(), principal.getProfileId(), roles);
        return ResponseEntity.noContent().build();
    }

    // =====================================================================
    // Helper
    // =====================================================================
    private List<String> getRoles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
    }
}
