package com.hospital.patientservice.util;

import com.hospital.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Sinh mã bệnh nhân theo chuẩn HIS: BN-YYYY-XXXXX
 * Ví dụ: BN-2026-00001, BN-2026-00002
 */
@Component
@RequiredArgsConstructor
public class PatientCodeGenerator {

    private final PatientRepository patientRepository;

    public synchronized String generate() {
        int year = LocalDate.now().getYear();
        long count = patientRepository.countByPatientCodeStartingWith("BN-" + year);
        long nextSeq = count + 1;
        return String.format("BN-%d-%05d", year, nextSeq);
    }
}
