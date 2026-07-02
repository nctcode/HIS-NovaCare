package com.hospital.patientservice.service;

import com.hospital.patientservice.domain.Encounter;
import com.hospital.patientservice.domain.Patient;
import com.hospital.patientservice.dto.EncounterRequest;
import com.hospital.patientservice.dto.PatientRegistrationRequest;
import com.hospital.patientservice.dto.PatientRequest;
import com.hospital.patientservice.dto.UserRegisteredEvent;
import com.hospital.patientservice.exception.PatientAlreadyExistsException;
import com.hospital.patientservice.repository.EncounterRepository;
import com.hospital.patientservice.repository.PatientRepository;
import com.hospital.patientservice.util.PatientCodeGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final PatientCodeGenerator patientCodeGenerator;

    // ─────────────── READ ───────────────────────────────────────────────────

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bệnh nhân với ID: " + id));
    }

    public List<Patient> searchPatients(String query) {
        return patientRepository.searchPatients(query);
    }

    // ─────────────── REGISTRATION (Luồng 1: Đăng ký trực tiếp tại quầy) ───

    /**
     * API đăng ký bệnh nhân mới với đầy đủ thông tin hành chính.
     * Áp dụng Deduplication Logic trước khi lưu.
     */
    @Transactional
    public Patient registerPatient(PatientRegistrationRequest request) {
        log.info("[PatientService] Bắt đầu đăng ký bệnh nhân: CCCD={}", request.getCccd());

        // ── Bước 1: Deduplication Check ─────────────────────────────────────
        patientRepository.findByCccd(request.getCccd()).ifPresent(existing -> {
            String msg = String.format(
                "Hồ sơ bệnh nhân đã tồn tại trên hệ thống với Mã bệnh nhân là: %s",
                existing.getPatientCode());
            log.warn("[PatientService] Trùng CCCD: {}", msg);
            throw new PatientAlreadyExistsException(msg, existing.getPatientCode());
        });

        if (request.getBhyt() != null && !request.getBhyt().isBlank()) {
            patientRepository.findByBhyt(request.getBhyt()).ifPresent(existing -> {
                String msg = String.format(
                    "Số BHYT đã được đăng ký với Mã bệnh nhân: %s",
                    existing.getPatientCode());
                log.warn("[PatientService] Trùng BHYT: {}", msg);
                throw new PatientAlreadyExistsException(msg, existing.getPatientCode());
            });
        }

        // ── Bước 2: Sinh mã bệnh nhân BN-YYYY-XXXXX ────────────────────────
        String patientCode = patientCodeGenerator.generate();
        log.info("[PatientService] Sinh mã bệnh nhân mới: {}", patientCode);

        // ── Bước 3: Lưu DB ──────────────────────────────────────────────────
        Patient patient = Patient.builder()
                .patientCode(patientCode)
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
                .status(Patient.PatientStatus.ACTIVE)
                .build();

        Patient saved = patientRepository.save(patient);
        log.info("[PatientService] Đăng ký thành công: patientCode={}, id={}", patientCode, saved.getId());
        return saved;
    }

    // ─────────────── LEGACY CREATE (giữ lại cho admin quầy lễ tân) ─────────

    @Transactional
    public Patient createPatient(PatientRequest request) {
        if (request.getCccd() != null && patientRepository.findByCccd(request.getCccd()).isPresent()) {
            throw new RuntimeException("CCCD đã tồn tại trong hệ thống");
        }
        if (request.getBhyt() != null && !request.getBhyt().isBlank()
                && patientRepository.findByBhyt(request.getBhyt()).isPresent()) {
            throw new RuntimeException("Số BHYT đã tồn tại trong hệ thống");
        }
        String patientCode = patientCodeGenerator.generate();
        Patient patient = Patient.builder()
                .patientCode(patientCode)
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

    // ─────────────── EVENT-DRIVEN: Xử lý event từ identity-service ─────────

    /**
     * Xử lý UserRegisteredEvent từ RabbitMQ.
     * Tạo một bản ghi Patient với trạng thái PENDING_SETUP để chờ bệnh nhân
     * bổ sung thông tin CCCD/BHYT sau.
     */
    @Transactional
    public void handleUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("[PatientService] Nhận event UserRegistered: userId={}, username={}",
                event.getUserId(), event.getUsername());

        // Kiểm tra đã có hồ sơ liên kết với userId này chưa
        if (patientRepository.findByUserAccountId(event.getUserId()).isPresent()) {
            log.warn("[PatientService] Hồ sơ đã tồn tại cho userId={}, bỏ qua.", event.getUserId());
            return;
        }

        String patientCode = patientCodeGenerator.generate();

        // Tạo bản ghi Patient tối giản — bệnh nhân cần tự bổ sung thông tin sau
        Patient pending = Patient.builder()
                .patientCode(patientCode)
                .userAccountId(event.getUserId())
                .fullName(event.getFullName() != null ? event.getFullName() : event.getUsername())
                .email(event.getEmail())
                .phone(event.getPhone())
                .dateOfBirth(LocalDate.of(1990, 1, 1)) // placeholder, sẽ cập nhật sau
                .gender("Chưa cập nhật")
                .status(Patient.PatientStatus.PENDING_SETUP)
                .build();

        patientRepository.save(pending);
        log.info("[PatientService] Tạo hồ sơ chờ cập nhật: patientCode={}", patientCode);
    }

    // ─────────────── ENCOUNTER ──────────────────────────────────────────────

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

