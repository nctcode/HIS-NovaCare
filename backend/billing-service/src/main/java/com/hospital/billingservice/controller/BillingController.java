package com.hospital.billingservice.controller;

import com.hospital.billingservice.config.BillingPrincipal;
import com.hospital.billingservice.domain.DepositStatus;
import com.hospital.billingservice.domain.InvoiceStatus;
import com.hospital.billingservice.domain.PaymentMethod;
import com.hospital.billingservice.dto.*;
import com.hospital.billingservice.service.DepositService;
import com.hospital.billingservice.service.InvoiceService;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
@Slf4j
public class BillingController {

    private final InvoiceService invoiceService;
    private final DepositService depositService;

    @GetMapping("/invoices/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasAnyRole('ACCOUNTANT','ADMIN')")
    public ResponseEntity<List<InvoiceResponse>> getPatientInvoices(@PathVariable Long patientId) {
        return ResponseEntity.ok(invoiceService.getPatientInvoices(patientId));
    }

    @GetMapping("/invoices/{id}")
    public ResponseEntity<InvoiceResponse> getInvoiceById(
            @PathVariable Long id,
            @AuthenticationPrincipal BillingPrincipal principal) {
        
        InvoiceResponse invoice = invoiceService.getInvoiceById(id);
        
        boolean hasPrivilege = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ACCOUNTANT") || a.getAuthority().equals("ROLE_ADMIN"));
        boolean isOwner = principal.getProfileId() != null && principal.getProfileId().equals(invoice.getPatientId());

        if (!hasPrivilege && !isOwner) {
            throw new AccessDeniedException("Bạn không có quyền truy cập hóa đơn này");
        }
        
        return ResponseEntity.ok(invoice);
    }

    @GetMapping("/invoices/status/{status}")
    @PreAuthorize("hasAnyRole('ACCOUNTANT','ADMIN')")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByStatus(@PathVariable InvoiceStatus status) {
        return ResponseEntity.ok(invoiceService.getInvoicesByStatus(status));
    }

    @GetMapping("/invoices/overdue")
    @PreAuthorize("hasRole('ACCOUNTANT')")
    public ResponseEntity<List<InvoiceResponse>> getOverdueInvoices() {
        return ResponseEntity.ok(invoiceService.getOverdueInvoices());
    }

    @GetMapping("/invoices/filter")
    @PreAuthorize("hasAnyRole('ACCOUNTANT','ADMIN')")
    public ResponseEntity<List<InvoiceResponse>> filterInvoices(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) InvoiceStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate) {
        return ResponseEntity.ok(invoiceService.filterInvoices(patientId, status, fromDate, toDate));
    }

    @PostMapping("/payments")
    @PreAuthorize("hasAnyRole('ACCOUNTANT','PATIENT','ADMIN')")
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request,
            @AuthenticationPrincipal BillingPrincipal principal) {
        
        // Patients can only pay their own invoices
        if (principal.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ACCOUNTANT") || a.getAuthority().equals("ROLE_ADMIN"))) {
            InvoiceResponse invoice = invoiceService.getInvoiceById(request.getInvoiceId());
            if (principal.getProfileId() == null || !principal.getProfileId().equals(invoice.getPatientId())) {
                throw new AccessDeniedException("Bạn không thể thanh toán hóa đơn của người khác");
            }
        }
        
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.processPayment(request));
    }

    @PostMapping("/invoices/{id}/apply-deposit")
    @PreAuthorize("hasAnyRole('ACCOUNTANT','ADMIN')")
    public ResponseEntity<InvoiceResponse> applyDeposit(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(invoiceService.applyPatientDeposit(id, amount));
    }

    @DeleteMapping("/invoices/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<InvoiceResponse> cancelInvoice(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.cancelInvoice(id));
    }

    @PostMapping("/deposits")
    @PreAuthorize("hasRole('ACCOUNTANT')")
    public ResponseEntity<DepositResponse> createDeposit(@Valid @RequestBody DepositRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(depositService.createDeposit(request));
    }

    @GetMapping("/deposits/patient/{patientId}")
    @PreAuthorize("#patientId == principal.profileId or hasRole('ACCOUNTANT')")
    public ResponseEntity<List<DepositResponse>> getPatientDeposits(@PathVariable Long patientId) {
        return ResponseEntity.ok(depositService.getPatientDeposits(patientId));
    }

    @PostMapping("/deposits/{id}/refund")
    @PreAuthorize("hasRole('ACCOUNTANT')")
    public ResponseEntity<DepositResponse> refundDeposit(@PathVariable Long id) {
        return ResponseEntity.ok(depositService.refundDeposit(id));
    }

    @PostMapping("/admin/trigger-overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> triggerOverdueCheck() {
        invoiceService.markOverdueInvoices();
        return ResponseEntity.ok().build();
    }
}
