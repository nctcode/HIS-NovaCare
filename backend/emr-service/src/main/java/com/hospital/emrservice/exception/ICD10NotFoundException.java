package com.hospital.emrservice.exception;

public class ICD10NotFoundException extends RuntimeException {
    public ICD10NotFoundException(String code) {
        super("ICD-10 code not found: " + code);
    }
}
