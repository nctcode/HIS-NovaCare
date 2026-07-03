package com.hospital.labservice.controller;

import com.hospital.labservice.config.LabPrincipal;
import com.hospital.labservice.dto.*;
import com.hospital.labservice.service.LabOrderService;
import com.hospital.labservice.service.LabTestCatalogService;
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
@RequestMapping("/api/v1/lab")
@RequiredArgsConstructor
@Slf4j
public class LabController {

    private final LabOrderService orderService;
    private final LabTestCatalogService catalogService;

    @PostMapping("/orders")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<LabOrderResponse> createOrder(
            @Valid @RequestBody LabOrderRequest request,
            @AuthenticationPrincipal LabPrincipal principal
    ) {
        log.info("Doctor {} ordering test code: {}", principal.getUsername(), request.getTestCode());
        LabOrderResponse response = orderService.createLabOrder(request, principal.getProfileId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/orders/encounter/{encounterId}")
    @PreAuthorize("hasAnyRole('DOCTOR','LAB_TECH','ADMIN')")
    public ResponseEntity<List<LabOrderResponse>> getEncounterOrders(@PathVariable("encounterId") Long encounterId) {
        return ResponseEntity.ok(orderService.getResultsByEncounter(encounterId));
    }

    @GetMapping("/orders/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasAnyRole('DOCTOR','LAB_TECH','ADMIN')")
    public ResponseEntity<List<LabOrderResponse>> getPatientOrders(@PathVariable("patientId") Long patientId) {
        return ResponseEntity.ok(orderService.getPatientOrders(patientId));
    }

    @GetMapping("/orders/filter")
    @PreAuthorize("hasAnyRole('DOCTOR','LAB_TECH','ADMIN')")
    public ResponseEntity<List<LabOrderResponse>> filterOrders(
            @RequestParam(value = "patientId", required = false) Long patientId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(value = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate
    ) {
        return ResponseEntity.ok(orderService.filterOrders(patientId, status, fromDate, toDate));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<LabOrderResponse> getOrderById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal LabPrincipal principal
    ) {
        LabOrderResponse response = orderService.getOrderById(id);
        
        // Security constraint: patients can only access their own results
        if (principal.getRoles().contains("PATIENT") && !principal.getProfileId().equals(response.getPatientId())) {
            throw new AccessDeniedException("Bạn không được phép xem kết quả xét nghiệm của bệnh nhân khác");
        }

        return ResponseEntity.ok(response);
    }

    @PutMapping("/orders/{id}/collect")
    @PreAuthorize("hasRole('LAB_TECH')")
    public ResponseEntity<LabOrderResponse> collectSample(
            @PathVariable("id") Long id,
            @Valid @RequestBody LabSampleRequest request,
            @AuthenticationPrincipal LabPrincipal principal
    ) {
        log.info("Technician {} collecting sample for order ID: {}", principal.getUsername(), id);
        LabOrderResponse response = orderService.collectSample(id, request, principal.getProfileId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/orders/{id}/process")
    @PreAuthorize("hasRole('LAB_TECH')")
    public ResponseEntity<LabOrderResponse> startProcessing(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderService.startProcessing(id));
    }

    @PostMapping("/orders/{id}/results")
    @PreAuthorize("hasRole('LAB_TECH')")
    public ResponseEntity<LabOrderResponse> submitResult(
            @PathVariable("id") Long id,
            @Valid @RequestBody LabResultRequest request,
            @AuthenticationPrincipal LabPrincipal principal
    ) {
        log.info("Technician {} submitting result value: {} for order ID: {}", principal.getUsername(), request.getResultValue(), id);
        LabOrderResponse response = orderService.submitResult(id, request, principal.getProfileId());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal LabPrincipal principal
    ) {
        orderService.cancelOrder(id, principal.getProfileId());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/catalog")
    public ResponseEntity<List<LabTestCatalogResponse>> getCatalog(@RequestParam(value = "query", required = false) String query) {
        return ResponseEntity.ok(catalogService.search(query));
    }

    @PostMapping("/catalog")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabTestCatalogResponse> createCatalogItem(@Valid @RequestBody LabTestCatalogResponse request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogService.create(request));
    }

    @GetMapping("/catalog/{code}")
    public ResponseEntity<LabTestCatalogResponse> getCatalogByCode(@PathVariable("code") String code) {
        return ResponseEntity.ok(catalogService.getByCode(code));
    }
}
