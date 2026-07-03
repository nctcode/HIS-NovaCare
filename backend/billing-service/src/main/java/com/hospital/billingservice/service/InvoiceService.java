package com.hospital.billingservice.service;

import com.hospital.billingservice.client.EncounterServiceClient;
import com.hospital.billingservice.client.MasterDataClient;
import com.hospital.billingservice.client.PatientServiceClient;
import com.hospital.billingservice.client.PrescriptionServiceClient;
import com.hospital.billingservice.domain.*;
import com.hospital.billingservice.dto.*;
import com.hospital.billingservice.event.InvoiceCreatedEvent;
import com.hospital.billingservice.event.PaymentReceivedEvent;
import com.hospital.billingservice.event.PrescriptionDispensedEvent;
import com.hospital.billingservice.event.LabResultReadyEvent;
import com.hospital.billingservice.event.ImagingResultReadyEvent;
import com.hospital.billingservice.exception.InvoiceAlreadyPaidException;
import com.hospital.billingservice.exception.InvoiceNotFoundException;
import com.hospital.billingservice.exception.InvalidInvoiceStatusException;
import com.hospital.billingservice.repository.InvoiceItemRepository;
import com.hospital.billingservice.repository.InvoiceRepository;
import com.hospital.billingservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final PaymentRepository paymentRepository;
    
    private final PatientServiceClient patientServiceClient;
    private final MasterDataClient masterDataClient;
    private final PrescriptionServiceClient prescriptionServiceClient;
    private final EncounterServiceClient encounterServiceClient;
    
    private final InsuranceIntegrationService insuranceService;
    private final DepositService depositService;
    
    private final RabbitTemplate rabbitTemplate;

    @Value("${billing.invoice.number.prefix:INV}")
    private String invoicePrefix;

    @Value("${billing.overdue.days:30}")
    private int overdueDays;

    @Transactional
    public InvoiceResponse createInvoiceForEncounter(Long encounterId) {
        // Prevent duplicate invoice for encounter
        Optional<Invoice> existingInvoice = invoiceRepository.findByEncounterId(encounterId);
        if (existingInvoice.isPresent()) {
            log.info("Invoice already exists for encounterId: {}, returning existing", encounterId);
            return mapToResponse(existingInvoice.get());
        }

        // Get details from EMR (fallback to basic name if calling Feign fails)
        EncounterResponseDto encounterDto = null;
        try {
            encounterDto = encounterServiceClient.getEncounterById(encounterId);
        } catch (Exception e) {
            log.warn("Failed to fetch encounter details from EMR-SERVICE for ID: {}", encounterId, e);
        }

        Long patientId = encounterDto != null ? encounterDto.getPatientId() : null;
        if (patientId == null) {
            throw new IllegalArgumentException("Encounter does not contain a patient ID");
        }

        // Generate Invoice Number
        String invoiceNo = generateInvoiceNumber();

        // Standard consultation catalog price
        BigDecimal consultPrice = BigDecimal.valueOf(150000.00); // 150k VND fallback
        String serviceName = "Khám lâm sàng thông thường";
        String serviceCode = "DV-001";

        try {
            ServiceCatalogDto catalog = masterDataClient.getServiceByCode(serviceCode);
            if (catalog != null) {
                consultPrice = catalog.getPrice();
                serviceName = catalog.getServiceName();
            }
        } catch (Exception e) {
            log.warn("Failed to fetch consultation service fee from MASTER-DATA-SERVICE, using fallback");
        }

        LocalDateTime issuedDate = LocalDateTime.now();
        LocalDate dueDate = LocalDate.now().plusDays(overdueDays);

        Invoice invoice = Invoice.builder()
                .invoiceNo(invoiceNo)
                .patientId(patientId)
                .encounterId(encounterId)
                .issuedDate(issuedDate)
                .dueDate(dueDate)
                .status(InvoiceStatus.PENDING)
                .discountAmount(BigDecimal.ZERO)
                .paidAmount(BigDecimal.ZERO)
                .build();

        invoice = invoiceRepository.save(invoice);

        // Add Consultation Invoice Item
        InvoiceItem consultItem = InvoiceItem.builder()
                .invoice(invoice)
                .serviceCode(serviceCode)
                .serviceName(serviceName)
                .quantity(1)
                .unitPrice(consultPrice)
                .amount(consultPrice)
                .referenceId(encounterId)
                .referenceType("ENCOUNTER")
                .build();

        invoiceItemRepository.save(consultItem);
        invoice.getItems().add(consultItem);

        // Re-calculate totals
        recalculateTotals(invoice);
        invoice = invoiceRepository.save(invoice);

        log.info("Created invoice {} for encounter {}", invoice.getInvoiceNo(), encounterId);

        // Publish Event
        publishInvoiceCreated(invoice);

        return mapToResponse(invoice);
    }

    @Transactional
    public InvoiceResponse addPrescriptionToInvoice(Long prescriptionId, PrescriptionDispensedEvent dispenseEvent) {
        PrescriptionDto prescription = null;
        try {
            prescription = prescriptionServiceClient.getPrescriptionById(prescriptionId);
        } catch (Exception e) {
            log.error("Failed to retrieve prescription details via Feign for ID: {}", prescriptionId, e);
        }

        if (prescription == null) {
            throw new IllegalArgumentException("Không thể tìm thấy đơn thuốc hoặc lỗi kết nối");
        }

        Long encounterId = prescription.getEncounterId();
        Invoice invoice;

        if (encounterId != null) {
            Optional<Invoice> existingInvoice = invoiceRepository.findByEncounterId(encounterId);
            if (existingInvoice.isPresent()) {
                invoice = existingInvoice.get();
            } else {
                // If EMR didn't complete / compile invoice yet, initialize one
                invoice = createInvoiceDraft(prescription.getPatientId(), encounterId);
            }
        } else {
            // Outpatient without encounter
            invoice = createInvoiceDraft(prescription.getPatientId(), null);
        }

        // Add prescription items to invoice
        if (prescription.getItems() != null) {
            for (PrescriptionItemDto item : prescription.getItems()) {
                // To prevent adding duplicate prescription items, verify if reference already exists
                List<InvoiceItem> existingItems = invoiceItemRepository.findByReferenceIdAndReferenceType(item.getId(), "PRESCRIPTION");
                if (!existingItems.isEmpty()) {
                    continue;
                }

                InvoiceItem invoiceItem = InvoiceItem.builder()
                        .invoice(invoice)
                        .serviceCode(item.getMedicineCode())
                        .serviceName(item.getMedicineName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .amount(item.getAmount())
                        .referenceId(item.getId())
                        .referenceType("PRESCRIPTION")
                        .build();

                invoiceItemRepository.save(invoiceItem);
                invoice.getItems().add(invoiceItem);
            }
        }

        recalculateTotals(invoice);
        invoice = invoiceRepository.save(invoice);

        log.info("Prescription RX {} added to invoice {}", prescription.getPrescriptionNo(), invoice.getInvoiceNo());
        return mapToResponse(invoice);
    }

    @Transactional
    public InvoiceResponse addLabChargeToInvoice(LabResultReadyEvent event) {
        log.info("Adding LIS test charge to invoice for encounter: {}, test: {}", event.getEncounterId(), event.getTestCode());
        Long encounterId = event.getEncounterId();
        Invoice invoice;

        if (encounterId != null) {
            Optional<Invoice> existingInvoice = invoiceRepository.findByEncounterId(encounterId);
            if (existingInvoice.isPresent()) {
                invoice = existingInvoice.get();
            } else {
                invoice = createInvoiceDraft(event.getPatientId(), encounterId);
            }
        } else {
            invoice = createInvoiceDraft(event.getPatientId(), null);
        }

        List<InvoiceItem> existingItems = invoiceItemRepository.findByReferenceIdAndReferenceType(event.getLabOrderId(), "LAB");
        if (existingItems.isEmpty()) {
            InvoiceItem invoiceItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .serviceCode(event.getTestCode())
                    .serviceName(event.getTestName())
                    .quantity(1)
                    .unitPrice(event.getPrice() != null ? event.getPrice() : BigDecimal.ZERO)
                    .amount(event.getPrice() != null ? event.getPrice() : BigDecimal.ZERO)
                    .referenceId(event.getLabOrderId())
                    .referenceType("LAB")
                    .build();

            invoiceItemRepository.save(invoiceItem);
            
            if (invoice.getItems() == null) {
                invoice.setItems(new ArrayList<>());
            }
            invoice.getItems().add(invoiceItem);
            
            recalculateTotals(invoice);
            invoice = invoiceRepository.save(invoice);
            log.info("Lab order {} charge added to invoice {}", event.getOrderCode(), invoice.getInvoiceNo());
        }

        return mapToResponse(invoice);
    }

    @Transactional
    public InvoiceResponse addImagingChargeToInvoice(ImagingResultReadyEvent event) {
        log.info("Adding RIS imaging charge to invoice for encounter: {}, modality: {}", event.getEncounterId(), event.getModalityCode());
        Long encounterId = event.getEncounterId();
        Invoice invoice;

        if (encounterId != null) {
            Optional<Invoice> existingInvoice = invoiceRepository.findByEncounterId(encounterId);
            if (existingInvoice.isPresent()) {
                invoice = existingInvoice.get();
            } else {
                invoice = createInvoiceDraft(event.getPatientId(), encounterId);
            }
        } else {
            invoice = createInvoiceDraft(event.getPatientId(), null);
        }

        List<InvoiceItem> existingItems = invoiceItemRepository.findByReferenceIdAndReferenceType(event.getImagingOrderId(), "RIS");
        if (existingItems.isEmpty()) {
            BigDecimal basePrice = event.getPrice() != null ? event.getPrice() : BigDecimal.ZERO;
            BigDecimal contrastPrice = event.getContrastPrice() != null ? event.getContrastPrice() : BigDecimal.ZERO;
            BigDecimal finalPrice = basePrice;
            if (Boolean.TRUE.equals(event.getRequiresContrast())) {
                finalPrice = finalPrice.add(contrastPrice);
            }

            InvoiceItem invoiceItem = InvoiceItem.builder()
                    .invoice(invoice)
                    .serviceCode(event.getModalityCode())
                    .serviceName(event.getModalityName())
                    .quantity(1)
                    .unitPrice(finalPrice)
                    .amount(finalPrice)
                    .referenceId(event.getImagingOrderId())
                    .referenceType("RIS")
                    .build();

            invoiceItemRepository.save(invoiceItem);

            if (invoice.getItems() == null) {
                invoice.setItems(new ArrayList<>());
            }
            invoice.getItems().add(invoiceItem);

            recalculateTotals(invoice);
            invoice = invoiceRepository.save(invoice);
            log.info("Imaging order {} charge added to invoice {}", event.getOrderCode(), invoice.getInvoiceNo());
        }

        return mapToResponse(invoice);
    }

    private Invoice createInvoiceDraft(Long patientId, Long encounterId) {
        String invoiceNo = generateInvoiceNumber();
        Invoice invoice = Invoice.builder()
                .invoiceNo(invoiceNo)
                .patientId(patientId)
                .encounterId(encounterId)
                .issuedDate(LocalDateTime.now())
                .dueDate(LocalDate.now().plusDays(overdueDays))
                .status(InvoiceStatus.PENDING)
                .discountAmount(BigDecimal.ZERO)
                .paidAmount(BigDecimal.ZERO)
                .build();
        return invoiceRepository.save(invoice);
    }

    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Invoice invoice = invoiceRepository.findById(request.getInvoiceId())
                .orElseThrow(() -> new InvoiceNotFoundException("Không tìm thấy hóa đơn ID: " + request.getInvoiceId()));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvoiceAlreadyPaidException("Hóa đơn đã được thanh toán đầy đủ trước đó");
        }
        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new InvalidInvoiceStatusException("Không thể thanh toán hóa đơn đã bị hủy");
        }

        BigDecimal remainingPayable = invoice.getPatientPayable().subtract(invoice.getPaidAmount());
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền thanh toán phải lớn hơn 0");
        }

        // Record payment
        Payment payment = Payment.builder()
                .invoice(invoice)
                .paymentMethod(request.getPaymentMethod())
                .amount(request.getAmount())
                .referenceNo(request.getReferenceNo())
                .paidAt(LocalDateTime.now())
                .notes(request.getNotes())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        invoice.getPayments().add(savedPayment);

        // Update paid amount
        invoice.setPaidAmount(invoice.getPaidAmount().add(request.getAmount()));

        // Update status
        if (invoice.getPaidAmount().compareTo(invoice.getPatientPayable()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIAL);
        }

        invoiceRepository.save(invoice);

        // Publish event
        publishPaymentReceived(savedPayment);

        return mapPaymentToResponse(savedPayment);
    }

    @Transactional
    public InvoiceResponse applyPatientDeposit(Long invoiceId, BigDecimal amount) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Không tìm thấy hóa đơn ID: " + invoiceId));

        if (invoice.getStatus() == InvoiceStatus.PAID || invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new InvalidInvoiceStatusException("Trạng thái hóa đơn không hợp lệ để áp dụng tạm ứng");
        }

        BigDecimal amountApplied = depositService.applyDepositForPatient(invoice.getPatientId(), amount);
        if (amountApplied.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Không có số dư tạm ứng khả dụng cho bệnh nhân này");
        }

        // Record as insurance/transfer transaction or custom deposit method
        Payment payment = Payment.builder()
                .invoice(invoice)
                .paymentMethod(PaymentMethod.TRANSFER)
                .amount(amountApplied)
                .referenceNo("DEPOSIT_ALLOCATION")
                .paidAt(LocalDateTime.now())
                .notes("Trích trừ từ tài khoản tạm ứng viện phí")
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        invoice.getPayments().add(savedPayment);

        invoice.setPaidAmount(invoice.getPaidAmount().add(amountApplied));
        if (invoice.getPaidAmount().compareTo(invoice.getPatientPayable()) >= 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIAL);
        }

        invoiceRepository.save(invoice);
        publishPaymentReceived(savedPayment);

        return mapToResponse(invoice);
    }

    @Transactional
    public InvoiceResponse cancelInvoice(Long invoiceId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new InvoiceNotFoundException("Không tìm thấy hóa đơn ID: " + invoiceId));

        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new InvalidInvoiceStatusException("Không thể hủy hóa đơn đã thanh toán hoàn tất");
        }

        // Only allow cancel within 7 days
        if (invoice.getIssuedDate().isBefore(LocalDateTime.now().minusDays(7))) {
            throw new InvalidInvoiceStatusException("Không thể hủy hóa đơn được phát hành quá 7 ngày");
        }

        invoice.setStatus(InvoiceStatus.CANCELLED);
        Invoice saved = invoiceRepository.save(invoice);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getPatientInvoices(Long patientId) {
        return invoiceRepository.findByPatientIdOrderByIssuedDateDesc(patientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException("Không tìm thấy hóa đơn ID: " + id));
        return mapToResponse(invoice);
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getInvoicesByStatus(InvoiceStatus status) {
        return invoiceRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getOverdueInvoices() {
        LocalDate today = LocalDate.now();
        return invoiceRepository.findByStatusAndDueDateBefore(InvoiceStatus.PENDING, today).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markOverdueInvoices() {
        LocalDate today = LocalDate.now();
        List<Invoice> pendingPastDue = invoiceRepository.findByStatusAndDueDateBefore(InvoiceStatus.PENDING, today);
        List<Invoice> partialPastDue = invoiceRepository.findByStatusAndDueDateBefore(InvoiceStatus.PARTIAL, today);

        List<Invoice> allPastDue = new ArrayList<>();
        allPastDue.addAll(pendingPastDue);
        allPastDue.addAll(partialPastDue);

        for (Invoice invoice : allPastDue) {
            invoice.setStatus(InvoiceStatus.OVERDUE);
            invoiceRepository.save(invoice);
            log.info("Invoice {} marked as OVERDUE", invoice.getInvoiceNo());
        }
    }

    @Transactional(readOnly = true)
    public List<InvoiceResponse> filterInvoices(Long patientId, InvoiceStatus status, LocalDateTime fromDate, LocalDateTime toDate) {
        return invoiceRepository.filterInvoices(patientId, status, fromDate, toDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void recalculateTotals(Invoice invoice) {
        BigDecimal total = BigDecimal.ZERO;
        for (InvoiceItem item : invoice.getItems()) {
            total = total.add(item.getAmount());
        }
        invoice.setTotalAmount(total);

        // Insurance calculation
        InsuranceCalculationResponse insuranceCalc = insuranceService.calculateInsurance(
                total, invoice.getPatientId(), invoice.getId()
        );
        
        invoice.setInsuranceAmount(insuranceCalc.getInsuranceCoverage());
        invoice.setPatientPayable(insuranceCalc.getPatientPayable().subtract(invoice.getDiscountAmount()));
    }

    private synchronized String generateInvoiceNumber() {
        String year = String.valueOf(LocalDate.now().getYear());
        String prefix = invoicePrefix + "-" + year + "-";
        
        String maxNo = invoiceRepository.findMaxInvoiceNo(prefix + "%");
        long nextSeq = 1;
        
        if (maxNo != null && maxNo.length() > prefix.length()) {
            String seqStr = maxNo.substring(prefix.length());
            try {
                nextSeq = Long.parseLong(seqStr) + 1;
            } catch (NumberFormatException e) {
                log.warn("Failed to parse sequence number from invoice number: {}", maxNo);
            }
        }
        
        return prefix + String.format("%05d", nextSeq);
    }

    private void publishInvoiceCreated(Invoice invoice) {
        try {
            InvoiceCreatedEvent event = InvoiceCreatedEvent.builder()
                    .invoiceId(invoice.getId())
                    .invoiceNo(invoice.getInvoiceNo())
                    .patientId(invoice.getPatientId())
                    .encounterId(invoice.getEncounterId())
                    .totalAmount(invoice.getTotalAmount())
                    .patientPayable(invoice.getPatientPayable())
                    .issuedDate(invoice.getIssuedDate())
                    .build();
            rabbitTemplate.convertAndSend("billing.exchange", "invoice.created", event);
        } catch (Exception e) {
            log.error("Failed to publish InvoiceCreatedEvent for invoice: {}", invoice.getInvoiceNo(), e);
        }
    }

    private void publishPaymentReceived(Payment payment) {
        try {
            PaymentReceivedEvent event = PaymentReceivedEvent.builder()
                    .paymentId(payment.getId())
                    .invoiceId(payment.getInvoice().getId())
                    .invoiceNo(payment.getInvoice().getInvoiceNo())
                    .patientId(payment.getInvoice().getPatientId())
                    .amount(payment.getAmount())
                    .paymentMethod(payment.getPaymentMethod().name())
                    .paidAt(payment.getPaidAt())
                    .build();
            rabbitTemplate.convertAndSend("billing.exchange", "payment.received", event);
        } catch (Exception e) {
            log.error("Failed to publish PaymentReceivedEvent for payment ID: {}", payment.getId(), e);
        }
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        String patientName = "Bệnh nhân " + invoice.getPatientId();
        String patientPhone = "";
        
        try {
            PatientDto patient = patientServiceClient.getPatientById(invoice.getPatientId());
            if (patient != null) {
                patientName = patient.getFullName();
                patientPhone = patient.getPhone();
            }
        } catch (Exception e) {
            log.warn("Could not retrieve patient details via Feign for ID: {}", invoice.getPatientId());
        }

        String encounterNo = "";
        if (invoice.getEncounterId() != null) {
            try {
                EncounterResponseDto encounter = encounterServiceClient.getEncounterById(invoice.getEncounterId());
                if (encounter != null) {
                    encounterNo = encounter.getEncounterNumber();
                }
            } catch (Exception e) {
                log.warn("Could not retrieve encounter details via Feign for ID: {}", invoice.getEncounterId());
            }
        }

        List<InvoiceItemResponse> items = invoice.getItems().stream()
                .map(item -> InvoiceItemResponse.builder()
                        .id(item.getId())
                        .serviceCode(item.getServiceCode())
                        .serviceName(item.getServiceName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .amount(item.getAmount())
                        .referenceId(item.getReferenceId())
                        .referenceType(item.getReferenceType())
                        .build())
                .collect(Collectors.toList());

        List<PaymentResponse> payments = invoice.getPayments().stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());

        return InvoiceResponse.builder()
                .id(invoice.getId())
                .invoiceNo(invoice.getInvoiceNo())
                .patientId(invoice.getPatientId())
                .patientName(patientName)
                .patientPhone(patientPhone)
                .encounterId(invoice.getEncounterId())
                .encounterNo(encounterNo)
                .totalAmount(invoice.getTotalAmount())
                .insuranceAmount(invoice.getInsuranceAmount())
                .patientPayable(invoice.getPatientPayable())
                .discountAmount(invoice.getDiscountAmount())
                .paidAmount(invoice.getPaidAmount())
                .status(invoice.getStatus().name())
                .statusDescription(invoice.getStatus().getDescription())
                .issuedDate(invoice.getIssuedDate())
                .dueDate(invoice.getDueDate())
                .notes(invoice.getNotes())
                .items(items)
                .payments(payments)
                .build();
    }

    private PaymentResponse mapPaymentToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .invoiceId(payment.getInvoice().getId())
                .paymentMethod(payment.getPaymentMethod().name())
                .paymentMethodDescription(payment.getPaymentMethod().getDescription())
                .amount(payment.getAmount())
                .referenceNo(payment.getReferenceNo())
                .paidAt(payment.getPaidAt())
                .performedBy(payment.getCreatedBy())
                .notes(payment.getNotes())
                .build();
    }
}
