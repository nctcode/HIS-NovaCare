package com.hospital.patientservice.service;

import com.hospital.patientservice.domain.Encounter;
import com.hospital.patientservice.domain.Patient;
import com.hospital.patientservice.dto.EncounterRequest;
import com.hospital.patientservice.dto.PatientRequest;
import com.hospital.patientservice.repository.EncounterRepository;
import com.hospital.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientService {
    
    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found"));
    }

    public List<Patient> searchPatients(String query) {
        return patientRepository.searchPatients(query);
    }

    @Transactional
    public Patient createPatient(PatientRequest request) {
        if (patientRepository.findByCccd(request.getCccd()).isPresent()) {
            throw new RuntimeException("CCCD already exists");
        }
        if (request.getBhyt() != null && !request.getBhyt().isEmpty() && 
            patientRepository.findByBhyt(request.getBhyt()).isPresent()) {
            throw new RuntimeException("BHYT already exists");
        }

        Patient patient = Patient.builder()
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .phone(request.getPhone())
                .email(request.getEmail())
                .address(request.getAddress())
                .cccd(request.getCccd())
                .bhyt(request.getBhyt())
                .bloodType(request.getBloodType())
                .emergencyContact(request.getEmergencyContact())
                .build();

        return patientRepository.save(patient);
    }

    public List<Encounter> getPatientEncounters(Long patientId) {
        return encounterRepository.findByPatientIdOrderByEncounterTimeDesc(patientId);
    }

    @Transactional
    public Encounter addEncounter(Long patientId, EncounterRequest request) {
        Patient patient = getPatientById(patientId);
        
        Encounter encounter = Encounter.builder()
                .patient(patient)
                .doctorId(request.getDoctorId())
                .reasonForVisit(request.getReasonForVisit())
                .bloodPressure(request.getBloodPressure())
                .heartRate(request.getHeartRate())
                .temperature(request.getTemperature())
                .weight(request.getWeight())
                .diagnosis(request.getDiagnosis())
                .icd10Code(request.getIcd10Code())
                .notes(request.getNotes())
                .build();
                
        return encounterRepository.save(encounter);
    }
}
