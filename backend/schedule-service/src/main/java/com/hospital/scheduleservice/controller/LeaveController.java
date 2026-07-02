package com.hospital.scheduleservice.controller;

import com.hospital.scheduleservice.domain.DoctorLeave;
import com.hospital.scheduleservice.dto.DoctorLeaveRequest;
import com.hospital.scheduleservice.service.DoctorLeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/schedule/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final DoctorLeaveService doctorLeaveService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DoctorLeave>> getAllLeaves() {
        return ResponseEntity.ok(doctorLeaveService.getAllLeaves());
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<DoctorLeave>> getLeavesByDoctorAndRange(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(doctorLeaveService.getLeavesByDoctorAndDateRange(doctorId, from, to));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorLeave> getLeaveById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorLeaveService.getLeaveById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<DoctorLeave> createLeave(@Valid @RequestBody DoctorLeaveRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorLeaveService.createLeave(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<Void> deleteLeave(@PathVariable Long id) {
        doctorLeaveService.deleteLeave(id);
        return ResponseEntity.noContent().build();
    }
}
