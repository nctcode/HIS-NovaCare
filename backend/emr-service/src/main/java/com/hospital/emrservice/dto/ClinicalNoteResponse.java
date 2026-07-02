package com.hospital.emrservice.dto;

import com.hospital.emrservice.domain.NoteType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ClinicalNoteResponse {
    private Long id;
    private Long encounterId;
    private NoteType noteType;
    private String content;
    private LocalDateTime createdAt;
    private String createdBy;
}
