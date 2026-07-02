package com.hospital.emrservice.repository;

import com.hospital.emrservice.domain.ClinicalNote;
import com.hospital.emrservice.domain.NoteType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClinicalNoteRepository extends JpaRepository<ClinicalNote, Long> {

    List<ClinicalNote> findByEncounterIdOrderByCreatedAtDesc(Long encounterId);

    List<ClinicalNote> findByEncounterIdAndNoteTypeOrderByCreatedAtDesc(Long encounterId, NoteType noteType);
}
