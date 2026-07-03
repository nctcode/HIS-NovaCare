package com.hospital.risservice.controller;

import com.hospital.risservice.config.RisPrincipal;
import com.hospital.risservice.dto.*;
import com.hospital.risservice.service.ImagingModalityService;
import com.hospital.risservice.service.ImagingOrderService;
import com.hospital.risservice.service.ImagingStudyService;
import com.hospital.risservice.service.ImagingReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ris")
@RequiredArgsConstructor
@Slf4j
public class RisController {

    private final ImagingOrderService orderService;
    private final ImagingModalityService modalityService;
    private final ImagingStudyService studyService;
    private final ImagingReportService reportService;

    @PostMapping("/orders")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<ImagingOrderResponse> createOrder(
            @Valid @RequestBody ImagingOrderRequest request,
            @AuthenticationPrincipal RisPrincipal principal
    ) {
        log.info("Doctor {} ordering imaging code: {}", principal.getUsername(), request.getModalityCode());
        ImagingOrderResponse response = orderService.createImagingOrder(request, principal.getProfileId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/orders/encounter/{encounterId}")
    @PreAuthorize("hasAnyRole('DOCTOR','RADIOLOGY_TECH','ADMIN')")
    public ResponseEntity<List<ImagingOrderResponse>> getEncounterOrders(@PathVariable("encounterId") Long encounterId) {
        return ResponseEntity.ok(orderService.getOrdersByEncounter(encounterId));
    }

    @GetMapping("/orders/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasAnyRole('DOCTOR','RADIOLOGY_TECH','ADMIN')")
    public ResponseEntity<List<ImagingOrderResponse>> getPatientOrders(@PathVariable("patientId") Long patientId) {
        return ResponseEntity.ok(orderService.getPatientOrders(patientId));
    }

    @GetMapping("/orders/filter")
    @PreAuthorize("hasAnyRole('DOCTOR','RADIOLOGY_TECH','ADMIN')")
    public ResponseEntity<List<ImagingOrderResponse>> filterOrders(
            @RequestParam(value = "patientId", required = false) Long patientId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ) {
        return ResponseEntity.ok(orderService.filterOrders(patientId, status, fromDate, toDate));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<ImagingOrderResponse> getOrderById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal RisPrincipal principal
    ) {
        ImagingOrderResponse response = orderService.getOrderById(id);

        // Security check
        if (principal.getRoles().contains("PATIENT") && !principal.getProfileId().equals(response.getPatientId())) {
            throw new AccessDeniedException("Bạn không được phép xem kết quả của bệnh nhân khác");
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/orders/{id}/schedule")
    @PreAuthorize("hasRole('RADIOLOGY_TECH')")
    public ResponseEntity<ImagingOrderResponse> scheduleOrder(
            @PathVariable("id") Long id,
            @Valid @RequestBody ImagingScheduleRequest request
    ) {
        return ResponseEntity.ok(orderService.scheduleOrder(id, request));
    }

    @PutMapping("/orders/{id}/start")
    @PreAuthorize("hasRole('RADIOLOGY_TECH')")
    public ResponseEntity<ImagingOrderResponse> startAcquisition(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.startAcquisition(id));
    }

    @PostMapping("/orders/{id}/study")
    @PreAuthorize("hasRole('RADIOLOGY_TECH')")
    public ResponseEntity<Void> associateStudy(
            @PathVariable("id") Long id,
            @Valid @RequestBody ImagingStudyRequest request
    ) {
        studyService.associateStudy(id, request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/orders/{id}/complete")
    @PreAuthorize("hasRole('RADIOLOGY_TECH')")
    public ResponseEntity<ImagingOrderResponse> completeOrder(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.completeOrder(id));
    }

    @PostMapping("/orders/{id}/report")
    @PreAuthorize("hasRole('RADIOLOGIST')")
    public ResponseEntity<ImagingReportResponse> createReport(
            @PathVariable("id") Long id,
            @Valid @RequestBody ImagingReportRequest request,
            @AuthenticationPrincipal RisPrincipal principal
    ) {
        return ResponseEntity.ok(reportService.createOrUpdateReport(id, request, principal.getProfileId()));
    }

    @PutMapping("/reports/{id}/submit")
    @PreAuthorize("hasRole('RADIOLOGIST')")
    public ResponseEntity<ImagingReportResponse> submitReport(@PathVariable("id") Long id) {
        return ResponseEntity.ok(reportService.submitReport(id));
    }

    @PutMapping("/reports/{id}/validate")
    @PreAuthorize("hasRole('RADIOLOGIST')")
    public ResponseEntity<ImagingReportResponse> validateReport(@PathVariable("id") Long id) {
        return ResponseEntity.ok(reportService.validateReport(id));
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<Void> cancelOrder(@PathVariable("id") Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/modalities")
    public ResponseEntity<List<ImagingModalityResponse>> getActiveModalities() {
        return ResponseEntity.ok(modalityService.getAllActiveModalities());
    }

    @PostMapping("/modalities")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ImagingModalityResponse> createModality(@Valid @RequestBody ImagingModalityResponse request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(modalityService.createModality(request));
    }
}
