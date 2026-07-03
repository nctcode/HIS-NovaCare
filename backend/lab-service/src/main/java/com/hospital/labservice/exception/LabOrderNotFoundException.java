package com.hospital.labservice.exception;

public class LabOrderNotFoundException extends RuntimeException {
    public LabOrderNotFoundException(String message) {
        super(message);
    }
}
