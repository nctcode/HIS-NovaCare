package com.hospital.prescriptionservice.service;

import com.hospital.prescriptionservice.client.EncounterServiceClient;
import com.hospital.prescriptionservice.client.IdentityServiceClient;
import com.hospital.prescriptionservice.client.MasterDataClient;
import com.hospital.prescriptionservice.client.PatientServiceClient;
import com.hospital.prescriptionservice.domain.Prescription;
import com.hospital.prescriptionservice.domain.PrescriptionItem;
import com.hospital.prescriptionservice.domain.PrescriptionStatus;
import com.hospital.prescriptionservice.dto.*;
import com.hospital.prescriptionservice.exception.EncounterNotInProgressException;
import com.hospital.prescriptionservice.exception.InvalidStatusTransitionException;
import com.hospital.prescriptionservice.exception.MedicineNotFoundException;
import com.hospital.prescriptionservice.repository.PrescriptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrescriptionServiceTest {

    @Mock
    private PrescriptionRepository repository;
    @Mock
    private EncounterServiceClient encounterClient;
    @Mock
    private PatientServiceClient patientClient;
    @Mock
    private IdentityServiceClient identityClient;
    @Mock
    private MasterDataClient masterDataClient;
    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private PrescriptionService service;

    private PrescriptionRequest request;
    private EncounterResponseDto encounterDto;
    private PatientSummaryDto patientDto;
    private StaffSummaryDto doctorDto;
    private MedicineDto medicineDto;

    @BeforeEach
    void setUp() {
        PrescriptionItemRequest itemReq = new PrescriptionItemRequest();
        itemReq.setMedicineId(1L);
        itemReq.setDosage("500mg");
        itemReq.setFrequency("2 lần/ngày");
        itemReq.setDurationDays(5);
        itemReq.setQuantity(10);
        itemReq.setIsSubstituteAllowed(false);

        request = new PrescriptionRequest();
        request.setEncounterId(1L);
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setItems(Collections.singletonList(itemReq));

        encounterDto = new EncounterResponseDto();
        encounterDto.setId(1L);
        encounterDto.setStatus("IN_PROGRESS");

        patientDto = new PatientSummaryDto();
        patientDto.setId(1L);
        patientDto.setFullName("Nguyễn Văn A");

        doctorDto = new StaffSummaryDto();
        doctorDto.setId(1L);
        doctorDto.setFullName("Bác sĩ B");

        medicineDto = new MedicineDto();
        medicineDto.setId(1L);
        medicineDto.setCode("MED-01");
        medicineDto.setName("Paracetamol");
        medicineDto.setPrice(BigDecimal.valueOf(1500));
        medicineDto.setActive(true);
    }

    @Test
    void createPrescription_Success() {
        when(encounterClient.getEncounterById(1L)).thenReturn(encounterDto);
        when(patientClient.getPatientSummary(1L)).thenReturn(patientDto);
        when(identityClient.getStaffSummary(1L)).thenReturn(doctorDto);
        when(masterDataClient.getMedicineById(1L)).thenReturn(medicineDto);
        when(repository.countByIssuedAtBetween(any(), any())).thenReturn(0L);

        Prescription savedPrescription = Prescription.builder()
                .id(100L)
                .prescriptionNo("RX-2026-00001")
                .encounterId(1L)
                .patientId(1L)
                .doctorId(1L)
                .status(PrescriptionStatus.PENDING)
                .notes("Test")
                .build();
        
        PrescriptionItem item = PrescriptionItem.builder()
                .id(1L)
                .medicineId(1L)
                .dosage("500mg")
                .frequency("2 lần/ngày")
                .durationDays(5)
                .quantity(10)
                .build();
        savedPrescription.addItem(item);

        when(repository.save(any(Prescription.class))).thenReturn(savedPrescription);

        PrescriptionResponse response = service.createPrescription(request);

        assertNotNull(response);
        assertEquals("RX-2026-00001", response.getPrescriptionNo());
        assertEquals("Nguyễn Văn A", response.getPatientName());
        assertEquals("Bác sĩ B", response.getDoctorName());
        assertEquals(1, response.getItems().size());
        assertEquals(BigDecimal.valueOf(15000), response.getTotalAmount());

        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    void createPrescription_EncounterNotInProgress_ThrowsException() {
        encounterDto.setStatus("COMPLETED");
        when(encounterClient.getEncounterById(1L)).thenReturn(encounterDto);

        assertThrows(EncounterNotInProgressException.class, () -> service.createPrescription(request));
    }

    @Test
    void createPrescription_MedicineInactive_ThrowsException() {
        medicineDto.setActive(false);
        when(encounterClient.getEncounterById(1L)).thenReturn(encounterDto);
        when(patientClient.getPatientSummary(1L)).thenReturn(patientDto);
        when(identityClient.getStaffSummary(1L)).thenReturn(doctorDto);
        when(masterDataClient.getMedicineById(1L)).thenReturn(medicineDto);

        assertThrows(MedicineNotFoundException.class, () -> service.createPrescription(request));
    }

    @Test
    void updateStatus_Success() {
        Prescription p = Prescription.builder()
                .id(1L)
                .prescriptionNo("RX-01")
                .status(PrescriptionStatus.PENDING)
                .patientId(1L)
                .doctorId(1L)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(p));
        when(repository.save(any(Prescription.class))).thenReturn(p);

        PrescriptionResponse response = service.updateStatus(1L, PrescriptionStatus.DISPENSED);

        assertNotNull(response);
        assertEquals("DISPENSED", response.getStatus());
        verify(rabbitTemplate, times(1)).convertAndSend(anyString(), anyString(), any(Object.class));
    }

    @Test
    void updateStatus_InvalidTransition_ThrowsException() {
        Prescription p = Prescription.builder()
                .id(1L)
                .prescriptionNo("RX-01")
                .status(PrescriptionStatus.DISPENSED)
                .patientId(1L)
                .doctorId(1L)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(p));

        assertThrows(InvalidStatusTransitionException.class, () -> service.updateStatus(1L, PrescriptionStatus.CANCELLED));
    }
}
