package com.hospital.emrservice.service;

import com.hospital.emrservice.client.MasterDataClient;
import com.hospital.emrservice.domain.Diagnosis;
import com.hospital.emrservice.domain.Encounter;
import com.hospital.emrservice.domain.EncounterStatus;
import com.hospital.emrservice.dto.DiagnosisRequest;
import com.hospital.emrservice.dto.DiagnosisResponse;
import com.hospital.emrservice.dto.Icd10CodeDto;
import com.hospital.emrservice.exception.EncounterNotFoundException;
import com.hospital.emrservice.exception.ICD10NotFoundException;
import com.hospital.emrservice.exception.InvalidStatusTransitionException;
import com.hospital.emrservice.repository.DiagnosisRepository;
import com.hospital.emrservice.repository.EncounterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiagnosisService {

    private final DiagnosisRepository diagnosisRepository;
    private final EncounterRepository encounterRepository;
    private final MasterDataClient masterDataClient;

    @Transactional
    public DiagnosisResponse addDiagnosis(Long encounterId, DiagnosisRequest request) {
        log.info("[EMR] Adding diagnosis for encounterId={}: code={}", encounterId, request.getIcd10Code());

        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new EncounterNotFoundException(encounterId));

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Cannot add diagnosis to completed or cancelled encounter.");
        }

        // 1. Verify ICD-10 code exists
        try {
            Icd10CodeDto icd10 = masterDataClient.getIcd10ByCode(request.getIcd10Code());
            if (icd10 == null) {
                throw new ICD10NotFoundException(request.getIcd10Code());
            }
        } catch (Exception e) {
            log.error("Failed to validate ICD-10 code through Master Data Service: {}", e.getMessage());
            throw new ICD10NotFoundException(request.getIcd10Code() + " (Failed connection: " + e.getMessage() + ")");
        }

        // 2. If primary, make others not primary
        if (Boolean.TRUE.equals(request.getIsPrimary())) {
            resetPrimaryFlagForEncounter(encounterId);
        }

        Diagnosis diagnosis = Diagnosis.builder()
                .encounter(encounter)
                .icd10Code(request.getIcd10Code())
                .diagnosisName(request.getDiagnosisName())
                .isPrimary(request.getIsPrimary())
                .notes(request.getNotes())
                .build();

        Diagnosis saved = diagnosisRepository.save(diagnosis);

        return mapToResponse(saved);
    }

    @Transactional
    public DiagnosisResponse markAsPrimary(Long id) {
        Diagnosis diagnosis = diagnosisRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Diagnosis not found with id: " + id));

        Encounter encounter = diagnosis.getEncounter();
        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Cannot edit diagnosis for completed or cancelled encounter.");
        }

        resetPrimaryFlagForEncounter(encounter.getId());

        diagnosis.setIsPrimary(true);
        Diagnosis saved = diagnosisRepository.save(diagnosis);

        return mapToResponse(saved);
    }

    private void resetPrimaryFlagForEncounter(Long encounterId) {
        List<Diagnosis> existing = diagnosisRepository.findByEncounterIdAndIsPrimaryTrue(encounterId);
        for (Diagnosis diag : existing) {
            diag.setIsPrimary(false);
            diagnosisRepository.save(diag);
        }
    }

    private DiagnosisResponse mapToResponse(Diagnosis d) {
        return DiagnosisResponse.builder()
                .id(d.getId())
                .encounterId(d.getEncounter().getId())
                .icd10Code(d.getIcd10Code())
                .diagnosisName(d.getDiagnosisName())
                .isPrimary(d.getIsPrimary())
                .notes(d.getNotes())
                .createdAt(d.getCreatedAt())
                .createdBy(d.getCreatedBy())
                .build();
    }
}
