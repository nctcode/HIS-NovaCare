package com.hospital.patientservice.exception;

import lombok.Getter;

/**
 * Business exception khi hồ sơ bệnh nhân đã tồn tại trên hệ thống.
 */
@Getter
public class PatientAlreadyExistsException extends RuntimeException {

    private final String existingPatientCode;

    public PatientAlreadyExistsException(String message, String existingPatientCode) {
        super(message);
        this.existingPatientCode = existingPatientCode;
    }
}
