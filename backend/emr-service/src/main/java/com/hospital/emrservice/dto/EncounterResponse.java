package com.hospital.emrservice.dto;

import com.hospital.emrservice.domain.EncounterStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EncounterResponse {

    private Long id;
    private String encounterNumber;
    private Long patientId;
    private String patientName;
    private String patientPhone;
    private Integer patientAge;
    private String patientGender;
    private Long doctorId;
    private String doctorName;
    private Long appointmentId;
    private LocalDateTime encounterDate;
    private String chiefComplaint;
    private String historyOfPresentIllness;
    private String pastMedicalHistory;
    private String diagnosisSummary;
    private EncounterStatus status;
    private List<VitalSignsResponse> vitalSigns;
    private List<DiagnosisResponse> diagnoses;
    private List<ClinicalNoteResponse> clinicalNotes;
    private LocalDateTime createdAt;
    private String createdBy;
}
