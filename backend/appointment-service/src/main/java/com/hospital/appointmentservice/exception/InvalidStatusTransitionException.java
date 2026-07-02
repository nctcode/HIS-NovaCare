package com.hospital.appointmentservice.exception;

import com.hospital.appointmentservice.domain.AppointmentStatus;

public class InvalidStatusTransitionException extends RuntimeException {
    public InvalidStatusTransitionException(AppointmentStatus from, AppointmentStatus to) {
        super(String.format("Cannot transition appointment status from %s to %s", from.getDisplayName(), to.getDisplayName()));
    }
}
