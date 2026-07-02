package com.hospital.prescriptionservice.exception;

public class EncounterNotInProgressException extends RuntimeException {
    public EncounterNotInProgressException(String message) {
        super(message);
    }
}
