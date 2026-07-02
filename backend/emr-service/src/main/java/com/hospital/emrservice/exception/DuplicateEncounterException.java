package com.hospital.emrservice.exception;

public class DuplicateEncounterException extends RuntimeException {
    public DuplicateEncounterException(String message) {
        super(message);
    }
}
