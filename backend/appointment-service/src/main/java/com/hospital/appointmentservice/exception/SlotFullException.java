package com.hospital.appointmentservice.exception;

public class SlotFullException extends RuntimeException {
    public SlotFullException(Long doctorId, String date, String time) {
        super(String.format("Slot is fully booked: Doctor %d on %s at %s has no remaining capacity", doctorId, date, time));
    }
}
