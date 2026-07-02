package com.hospital.emrservice.exception;

public class EncounterNotFoundException extends RuntimeException {
    public EncounterNotFoundException(Long id) {
        super("Encounter not found with id: " + id);
    }
}
