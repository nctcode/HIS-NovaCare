package com.hospital.emrservice.service;

import com.hospital.emrservice.domain.ClinicalNote;
import com.hospital.emrservice.domain.Encounter;
import com.hospital.emrservice.domain.EncounterStatus;
import com.hospital.emrservice.dto.ClinicalNoteRequest;
import com.hospital.emrservice.dto.ClinicalNoteResponse;
import com.hospital.emrservice.exception.EncounterNotFoundException;
import com.hospital.emrservice.exception.InvalidStatusTransitionException;
import com.hospital.emrservice.repository.ClinicalNoteRepository;
import com.hospital.emrservice.repository.EncounterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClinicalNoteService {

    private final ClinicalNoteRepository clinicalNoteRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public ClinicalNoteResponse addClinicalNote(Long encounterId, ClinicalNoteRequest request) {
        log.info("[EMR] Adding clinical note for encounterId={}: type={}", encounterId, request.getNoteType());

        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new EncounterNotFoundException(encounterId));

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Cannot add notes to a completed or cancelled encounter.");
        }

        ClinicalNote note = ClinicalNote.builder()
                .encounter(encounter)
                .noteType(request.getNoteType())
                .content(request.getContent())
                .build();

        ClinicalNote saved = clinicalNoteRepository.save(note);

        return ClinicalNoteResponse.builder()
                .id(saved.getId())
                .encounterId(encounterId)
                .noteType(saved.getNoteType())
                .content(saved.getContent())
                .createdAt(saved.getCreatedAt())
                .createdBy(saved.getCreatedBy())
                .build();
    }
}
