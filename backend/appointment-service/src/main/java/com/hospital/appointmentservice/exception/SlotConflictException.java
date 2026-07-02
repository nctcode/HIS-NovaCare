package com.hospital.appointmentservice.exception;

public class SlotConflictException extends RuntimeException {
    public SlotConflictException(Long doctorId, String date, String time) {
        super(String.format("Slot conflict: Doctor %d already has an appointment on %s at %s", doctorId, date, time));
    }
}
