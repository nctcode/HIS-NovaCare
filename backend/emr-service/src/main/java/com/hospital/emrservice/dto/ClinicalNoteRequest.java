package com.hospital.emrservice.dto;

import com.hospital.emrservice.domain.NoteType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClinicalNoteRequest {

    private NoteType noteType;

    @NotBlank(message = "Note content is required")
    private String content;
}
