package com.hospital.patientservice.controller;

import com.hospital.patientservice.domain.Encounter;
import com.hospital.patientservice.domain.Patient;
import com.hospital.patientservice.dto.EncounterRequest;
import com.hospital.patientservice.dto.PatientRegistrationRequest;
import com.hospital.patientservice.dto.PatientRequest;
import com.hospital.patientservice.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @GetMapping
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    @GetMapping("/{id}")
    public Patient getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    @GetMapping("/search")
    public List<Patient> searchPatients(@RequestParam String query) {
        return patientService.searchPatients(query);
    }

    /**
     * API đăng ký bệnh nhân mới với Deduplication Logic.
     * Trả về lỗi 409 CONFLICT nếu CCCD/BHYT đã tồn tại kèm mã bệnh nhân.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Patient registerPatient(@Valid @RequestBody PatientRegistrationRequest request) {
        return patientService.registerPatient(request);
    }

    /** Giữ lại cho lễ tân/admin tạo hồ sơ nhanh từ Dashboard */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient createPatient(@Valid @RequestBody PatientRequest request) {
        return patientService.createPatient(request);
    }

    @GetMapping("/{id}/records")
    public List<Encounter> getPatientEncounters(@PathVariable Long id) {
        return patientService.getPatientEncounters(id);
    }

    @PostMapping("/{id}/records")
    @ResponseStatus(HttpStatus.CREATED)
    public Encounter addEncounter(@PathVariable Long id, @RequestBody EncounterRequest request) {
        return patientService.addEncounter(id, request);
    }
}

