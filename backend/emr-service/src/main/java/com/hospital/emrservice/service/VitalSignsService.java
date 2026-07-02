package com.hospital.emrservice.service;

import com.hospital.emrservice.domain.Encounter;
import com.hospital.emrservice.domain.EncounterStatus;
import com.hospital.emrservice.domain.VitalSigns;
import com.hospital.emrservice.dto.VitalSignsRequest;
import com.hospital.emrservice.dto.VitalSignsResponse;
import com.hospital.emrservice.exception.EncounterNotFoundException;
import com.hospital.emrservice.exception.InvalidStatusTransitionException;
import com.hospital.emrservice.repository.EncounterRepository;
import com.hospital.emrservice.repository.VitalSignsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class VitalSignsService {

    private final VitalSignsRepository vitalSignsRepository;
    private final EncounterRepository encounterRepository;

    @Transactional
    public VitalSignsResponse addVitalSigns(Long encounterId, VitalSignsRequest request) {
        log.info("[EMR] Adding vital signs for encounterId={}", encounterId);

        Encounter encounter = encounterRepository.findById(encounterId)
                .orElseThrow(() -> new EncounterNotFoundException(encounterId));

        if (encounter.getStatus() != EncounterStatus.IN_PROGRESS) {
            throw new InvalidStatusTransitionException("Cannot add vital signs to a completed or cancelled encounter.");
        }

        BigDecimal bmi = null;
        if (request.getHeightCm() != null && request.getWeightKg() != null 
                && request.getHeightCm().compareTo(BigDecimal.ZERO) > 0) {
            
            // height in meters = heightCm / 100
            BigDecimal heightMeters = request.getHeightCm().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            BigDecimal heightSquared = heightMeters.multiply(heightMeters);
            bmi = request.getWeightKg().divide(heightSquared, 2, RoundingMode.HALF_UP);
        }

        VitalSigns vitalSigns = VitalSigns.builder()
                .encounter(encounter)
                .heightCm(request.getHeightCm())
                .weightKg(request.getWeightKg())
                .bmi(bmi)
                .temperature(request.getTemperature())
                .pulse(request.getPulse())
                .respiratoryRate(request.getRespiratoryRate())
                .systolicBp(request.getSystolicBp())
                .diastolicBp(request.getDiastolicBp())
                .takenAt(LocalDateTime.now())
                .build();

        VitalSigns saved = vitalSignsRepository.save(vitalSigns);

        return VitalSignsResponse.builder()
                .id(saved.getId())
                .encounterId(encounterId)
                .heightCm(saved.getHeightCm())
                .weightKg(saved.getWeightKg())
                .bmi(saved.getBmi())
                .temperature(saved.getTemperature())
                .pulse(saved.getPulse())
                .respiratoryRate(saved.getRespiratoryRate())
                .systolicBp(saved.getSystolicBp())
                .diastolicBp(saved.getDiastolicBp())
                .takenAt(saved.getTakenAt())
                .createdBy(saved.getCreatedBy())
                .build();
    }
}
