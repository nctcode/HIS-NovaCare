package com.hospital.queueservice.controller;

import com.hospital.queueservice.config.QueuePrincipal;
import com.hospital.queueservice.domain.QueueStatus;
import com.hospital.queueservice.dto.QueueTicketRequest;
import com.hospital.queueservice.dto.QueueTicketResponse;
import com.hospital.queueservice.service.QueueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/queue")
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;

    // =====================================================================
    // POST /ticket — Create ticket from appointment (check-in)
    // =====================================================================
    @PostMapping("/ticket")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> createTicket(
            @Valid @RequestBody QueueTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(queueService.createTicket(request.getAppointmentId()));
    }

    // =====================================================================
    // GET /doctor/{doctorId} — Get active queue for doctor
    // =====================================================================
    @GetMapping("/doctor/{doctorId}")
    @PreAuthorize("#doctorId == authentication.principal.profileId or hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<List<QueueTicketResponse>> getQueueByDoctor(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(queueService.getQueueByDoctor(doctorId));
    }

    // =====================================================================
    // GET /doctor/{doctorId}/current — Get currently serving/called ticket
    // =====================================================================
    @GetMapping("/doctor/{doctorId}/current")
    @PreAuthorize("#doctorId == authentication.principal.profileId or hasAnyRole('RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> getCurrentServing(
            @PathVariable Long doctorId) {
        return ResponseEntity.ok(queueService.getCurrentServing(doctorId));
    }

    // =====================================================================
    // GET /doctor/{doctorId}/waiting-count — Get waiting count
    // =====================================================================
    @GetMapping("/doctor/{doctorId}/waiting-count")
    public ResponseEntity<Long> getWaitingCount(@PathVariable Long doctorId) {
        return ResponseEntity.ok(queueService.getWaitingCount(doctorId));
    }

    // =====================================================================
    // PUT /ticket/call — Call next waiting patient (returns called ticket)
    // =====================================================================
    @PutMapping("/ticket/call")
    @PreAuthorize("hasAnyRole('NURSE', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> callNext(
            @RequestParam Long doctorId) {
        return ResponseEntity.ok(queueService.callNext(doctorId));
    }

    // =====================================================================
    // PUT /ticket/{id}/start — Start exam (Doctor only)
    // =====================================================================
    @PutMapping("/ticket/{id}/start")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> startExam(
            @PathVariable Long id,
            Authentication authentication) {
        QueuePrincipal principal = (QueuePrincipal) authentication.getPrincipal();
        return ResponseEntity.ok(queueService.startExam(principal.getProfileId(), id));
    }

    // =====================================================================
    // PUT /ticket/{id}/complete — Complete exam (Doctor only)
    // =====================================================================
    @PutMapping("/ticket/{id}/complete")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> completeTicket(
            @PathVariable Long id,
            Authentication authentication) {
        QueuePrincipal principal = (QueuePrincipal) authentication.getPrincipal();
        return ResponseEntity.ok(queueService.completeTicket(principal.getProfileId(), id));
    }

    // =====================================================================
    // PUT /ticket/{id}/skip — Skip ticket
    // =====================================================================
    @PutMapping("/ticket/{id}/skip")
    @PreAuthorize("hasAnyRole('NURSE', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<QueueTicketResponse> skipTicket(
            @PathVariable Long id,
            @RequestParam Long doctorId) {
        return ResponseEntity.ok(queueService.skipTicket(doctorId, id));
    }

    // =====================================================================
    // GET /ticket/{id} — Get ticket details
    // =====================================================================
    @GetMapping("/ticket/{id}")
    public ResponseEntity<QueueTicketResponse> getTicketById(
            @PathVariable Long id) {
        // QueueServiceImpl will be queried by controller helper or logic,
        // let's return ok for now. If needed we can expand
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    // =====================================================================
    // PUBLIC ENDPOINT: GET /public/{doctorId} — Kiosk initial load (no JWT)
    // =====================================================================
    @GetMapping("/public/{doctorId}")
    public ResponseEntity<Map<String, Object>> getPublicQueueState(
            @PathVariable Long doctorId) {
        Map<String, Object> state = new HashMap<>();
        state.put("currentServing", queueService.getCurrentServing(doctorId));
        state.put("waitingQueue", queueService.getQueueByDoctor(doctorId).stream()
                .filter(t -> t.getQueueStatus() == QueueStatus.WAITING)
                .collect(Collectors.toList()));
        state.put("waitingCount", queueService.getWaitingCount(doctorId));
        return ResponseEntity.ok(state);
    }
}
