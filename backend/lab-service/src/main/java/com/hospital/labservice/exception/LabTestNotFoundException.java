package com.hospital.labservice.exception;

public class LabTestNotFoundException extends RuntimeException {
    public LabTestNotFoundException(String message) {
        super(message);
    }
}
