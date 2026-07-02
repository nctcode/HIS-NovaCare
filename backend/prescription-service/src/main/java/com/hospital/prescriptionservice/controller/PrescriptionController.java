package com.hospital.prescriptionservice.controller;

import com.hospital.prescriptionservice.config.PrescriptionPrincipal;
import com.hospital.prescriptionservice.domain.PrescriptionStatus;
import com.hospital.prescriptionservice.dto.PrescriptionRequest;
import com.hospital.prescriptionservice.dto.PrescriptionResponse;
import com.hospital.prescriptionservice.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prescriptions")
@RequiredArgsConstructor
@Slf4j
public class PrescriptionController {

    private final PrescriptionService service;

    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @Valid @RequestBody PrescriptionRequest request,
            @AuthenticationPrincipal PrescriptionPrincipal principal) {
        
        // Security: Doctor can only create prescription for themselves
        if (principal.getProfileId() != null && !principal.getProfileId().equals(request.getDoctorId())) {
            throw new AccessDeniedException("Bạn không được phép kê đơn dưới tên bác sĩ khác.");
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createPrescription(request));
    }

    @GetMapping("/encounter/{encounterId}")
    @PreAuthorize("hasAnyRole('DOCTOR','PHARMACIST','ADMIN')")
    public ResponseEntity<List<PrescriptionResponse>> getByEncounter(@PathVariable Long encounterId) {
        return ResponseEntity.ok(service.getByEncounter(encounterId));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasAnyRole('DOCTOR','PHARMACIST','ADMIN')")
    public ResponseEntity<List<PrescriptionResponse>> getByPatient(@PathVariable Long patientId) {
        return ResponseEntity.ok(service.getByPatient(patientId));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('DOCTOR','PHARMACIST','ADMIN')")
    public ResponseEntity<List<PrescriptionResponse>> getByStatus(@PathVariable PrescriptionStatus status) {
        return ResponseEntity.ok(service.getByStatus(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrescriptionResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal PrescriptionPrincipal principal) {
        
        PrescriptionResponse response = service.getById(id);
        
        // Security: Only patient, doctor, pharmacist, or admin can view
        boolean hasAccess = principal.getUsername().equals("admin") || 
                (principal.getProfileId() != null && 
                    (principal.getProfileId().equals(response.getPatientId()) || 
                     principal.getProfileId().equals(response.getDoctorId())));
        
        // Or check roles
        boolean isStaff = SecurityContextAuthoritiesHelper.hasAnyRole("DOCTOR", "PHARMACIST", "ADMIN");

        if (!hasAccess && !isStaff) {
            throw new AccessDeniedException("Bạn không có quyền xem đơn thuốc này.");
        }
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('PHARMACIST','ADMIN')")
    public ResponseEntity<PrescriptionResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam PrescriptionStatus status) {
        return ResponseEntity.ok(service.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<Void> cancelPrescription(
            @PathVariable Long id,
            @AuthenticationPrincipal PrescriptionPrincipal principal) {
        
        PrescriptionResponse response = service.getById(id);
        
        // Only the doctor who issued it or admin can cancel it
        if (!principal.getUsername().equals("admin") && 
                (principal.getProfileId() == null || !principal.getProfileId().equals(response.getDoctorId()))) {
            throw new AccessDeniedException("Bạn không có quyền hủy đơn thuốc của bác sĩ khác.");
        }

        service.cancelPrescription(id);
        return ResponseEntity.noContent().build();
    }

    private static class SecurityContextAuthoritiesHelper {
        public static boolean hasAnyRole(String... roles) {
            org.springframework.security.core.context.SecurityContext context = 
                    org.springframework.security.core.context.SecurityContextHolder.getContext();
            if (context == null || context.getAuthentication() == null) {
                return false;
            }
            return context.getAuthentication().getAuthorities().stream()
                    .anyMatch(a -> {
                        for (String r : roles) {
                            if (a.getAuthority().equals("ROLE_" + r) || a.getAuthority().equals(r)) {
                                return true;
                            }
                        }
                        return false;
                    });
        }
    }
}
