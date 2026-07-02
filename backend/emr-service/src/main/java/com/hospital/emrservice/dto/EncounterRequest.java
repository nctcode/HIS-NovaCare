package com.hospital.emrservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EncounterRequest {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    private Long appointmentId;

    private String chiefComplaint;

    private String historyOfPresentIllness;

    private String pastMedicalHistory;

    private String diagnosisSummary;
}
