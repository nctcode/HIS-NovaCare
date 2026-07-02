package com.hospital.appointmentservice.util;

import com.hospital.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Generates unique appointment codes in format AP-YYYY-XXXXX.
 * Uses DB query instead of AtomicLong to be safe on service restart.
 * synchronized to prevent race conditions under concurrent requests.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentCodeGenerator {

    private final AppointmentRepository appointmentRepository;
    private static final DateTimeFormatter YEAR_FORMAT = DateTimeFormatter.ofPattern("yyyy");

    public synchronized String generate() {
        String year = LocalDate.now().format(YEAR_FORMAT);
        String prefix = "AP-" + year + "-";

        Optional<String> lastCode = appointmentRepository.findTopCodeByPrefix(prefix);

        int sequence = 1;
        if (lastCode.isPresent()) {
            String code = lastCode.get();
            try {
                String seqStr = code.substring(code.lastIndexOf("-") + 1);
                sequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
                log.warn("Could not parse sequence from code: {}. Starting from 1.", code);
            }
        }

        String generated = prefix + String.format("%05d", sequence);
        log.debug("Generated appointment code: {}", generated);
        return generated;
    }
}
