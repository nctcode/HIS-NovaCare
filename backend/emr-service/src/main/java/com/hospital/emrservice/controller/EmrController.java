package com.hospital.emrservice.controller;

import com.hospital.emrservice.config.EmrPrincipal;
import com.hospital.emrservice.dto.*;
import com.hospital.emrservice.service.ClinicalNoteService;
import com.hospital.emrservice.service.DiagnosisService;
import com.hospital.emrservice.service.EncounterService;
import com.hospital.emrservice.service.VitalSignsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/emr")
@RequiredArgsConstructor
@Slf4j
public class EmrController {

    private final EncounterService encounterService;
    private final VitalSignsService vitalSignsService;
    private final DiagnosisService diagnosisService;
    private final ClinicalNoteService clinicalNoteService;

    @PostMapping("/encounters")
    @PreAuthorize("hasAnyRole('DOCTOR','RECEPTIONIST','ADMIN')")
    public ResponseEntity<EncounterResponse> createEncounter(
            @Valid @RequestBody EncounterRequest request,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        // Security constraint: DOCTOR can only create encounter for themselves
        if (!principal.getUsername().equals("admin") && principal.getProfileId() != null 
                && !principal.getProfileId().equals(request.getDoctorId())) {
            throw new AccessDeniedException("You are not authorized to create encounters for another doctor.");
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(encounterService.createEncounter(request));
    }

    @PutMapping("/encounters/{id}/complete")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<EncounterResponse> completeEncounter(
            @PathVariable Long id,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        // Verify doctor ownership
        EncounterResponse encounter = encounterService.getById(id);
        if (!encounter.getDoctorId().equals(principal.getProfileId())) {
            throw new AccessDeniedException("You can only complete your own encounters.");
        }
        
        return ResponseEntity.ok(encounterService.completeEncounter(id));
    }

    @GetMapping("/encounters/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasAnyRole('DOCTOR','RECEPTIONIST','ADMIN')")
    public ResponseEntity<List<EncounterResponse>> getPatientEncounters(@PathVariable Long patientId) {
        return ResponseEntity.ok(encounterService.getByPatient(patientId));
    }

    @GetMapping("/encounters/doctor/{doctorId}")
    @PreAuthorize("#doctorId == principal.profileId or hasRole('ADMIN')")
    public ResponseEntity<List<EncounterResponse>> getDoctorEncounters(
            @PathVariable Long doctorId,
            @RequestParam(value = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(value = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(encounterService.getByDoctor(doctorId, from, to));
    }

    @GetMapping("/encounters/{id}")
    public ResponseEntity<EncounterResponse> getEncounterById(
            @PathVariable Long id,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        EncounterResponse response = encounterService.getById(id);
        
        // Security check: only the patient, the doctor of encounter, or receptionist/admin can view it
        boolean isAdminOrStaff = principal.getUsername().equals("admin") || 
                SecurityContextHolderGrantedAuthoritiesHelper.hasAnyRole(principal, "DOCTOR", "RECEPTIONIST", "ADMIN");
        
        boolean isOwner = principal.getProfileId() != null && 
                (principal.getProfileId().equals(response.getPatientId()) || principal.getProfileId().equals(response.getDoctorId()));

        if (!isAdminOrStaff && !isOwner) {
            throw new AccessDeniedException("You are not authorized to view this encounter.");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/encounters/{id}/vitals")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE')")
    public ResponseEntity<VitalSignsResponse> addVitalSigns(
            @PathVariable Long id,
            @RequestBody VitalSignsRequest request,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        // Verify doctor/nurse is authorized for this encounter
        EncounterResponse encounter = encounterService.getById(id);
        boolean isAssignedDoctor = principal.getProfileId() != null && principal.getProfileId().equals(encounter.getDoctorId());
        boolean isNurseOrAdmin = SecurityContextHolderGrantedAuthoritiesHelper.hasAnyRole(principal, "NURSE", "ADMIN");
        
        if (!isAssignedDoctor && !isNurseOrAdmin) {
            throw new AccessDeniedException("You are not authorized to add vital signs to this encounter.");
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(vitalSignsService.addVitalSigns(id, request));
    }

    @PostMapping("/encounters/{id}/diagnoses")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DiagnosisResponse> addDiagnosis(
            @PathVariable Long id,
            @Valid @RequestBody DiagnosisRequest request,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        EncounterResponse encounter = encounterService.getById(id);
        if (principal.getProfileId() != null && !principal.getProfileId().equals(encounter.getDoctorId())) {
            throw new AccessDeniedException("You can only add diagnosis to your own encounters.");
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(diagnosisService.addDiagnosis(id, request));
    }

    @PutMapping("/diagnoses/{id}/primary")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<DiagnosisResponse> markAsPrimary(
            @PathVariable Long id,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        return ResponseEntity.ok(diagnosisService.markAsPrimary(id));
    }

    @PostMapping("/encounters/{id}/notes")
    @PreAuthorize("hasAnyRole('DOCTOR','NURSE')")
    public ResponseEntity<ClinicalNoteResponse> addClinicalNote(
            @PathVariable Long id,
            @Valid @RequestBody ClinicalNoteRequest request,
            @AuthenticationPrincipal EmrPrincipal principal) {
        
        EncounterResponse encounter = encounterService.getById(id);
        boolean isAssignedDoctor = principal.getProfileId() != null && principal.getProfileId().equals(encounter.getDoctorId());
        boolean isNurseOrAdmin = SecurityContextHolderGrantedAuthoritiesHelper.hasAnyRole(principal, "NURSE", "ADMIN");
        
        if (!isAssignedDoctor && !isNurseOrAdmin) {
            throw new AccessDeniedException("You are not authorized to add notes to this encounter.");
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(clinicalNoteService.addClinicalNote(id, request));
    }

    // Helper class to extract roles
    private static class SecurityContextHolderGrantedAuthoritiesHelper {
        public static boolean hasAnyRole(EmrPrincipal principal, String... roles) {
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
