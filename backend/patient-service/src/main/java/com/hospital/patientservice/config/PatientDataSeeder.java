package com.hospital.patientservice.config;

import com.hospital.patientservice.domain.Encounter;
import com.hospital.patientservice.domain.Patient;
import com.hospital.patientservice.repository.EncounterRepository;
import com.hospital.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PatientDataSeeder implements CommandLineRunner {

    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (patientRepository.count() == 0) {
            log.info("[PatientDataSeeder] Bắt đầu seed dữ liệu bệnh nhân và lượt khám...");
            seedPatientsAndEncounters();
            log.info("[PatientDataSeeder] Seed dữ liệu hoàn tất.");
        } else {
            log.info("[PatientDataSeeder] Cơ sở dữ liệu bệnh nhân đã có dữ liệu. Bỏ qua seeding.");
        }
    }

    private void seedPatientsAndEncounters() {
        // Patient 1
        Patient p1 = Patient.builder()
                .patientCode("BN-2026-00001")
                .userAccountId(UUID.nameUUIDFromBytes("patient1".getBytes()).toString())
                .fullName("Nguyễn Văn A")
                .dateOfBirth(LocalDate.of(1985, 1, 15))
                .status(Patient.PatientStatus.ACTIVE)
                .gender("Nam")
                .phone("0987654321")
                .email("patient1@gmail.com")
                .address("123 Đường Lê Lợi, Quận 1, TP. Hồ Chí Minh")
                .cccd("012345678901")
                .bhyt("BHYT-001")
                .bloodType("A")
                .emergencyContact("Vợ - Nguyễn Thị Mai (0987654301)")
                .build();
        p1 = patientRepository.save(p1);

        // Patient 2
        Patient p2 = Patient.builder()
                .patientCode("BN-2026-00002")
                .userAccountId(UUID.nameUUIDFromBytes("patient2".getBytes()).toString())
                .fullName("Trần Thị B")
                .dateOfBirth(LocalDate.of(1990, 3, 20))
                .status(Patient.PatientStatus.ACTIVE)
                .gender("Nữ")
                .phone("0987654322")
                .email("patient2@gmail.com")
                .address("456 Đường Nguyễn Huệ, Quận 3, TP. Hồ Chí Minh")
                .cccd("012345678902")
                .bhyt("BHYT-002")
                .bloodType("B")
                .emergencyContact("Chồng - Trần Văn Hùng (0987654302)")
                .build();
        p2 = patientRepository.save(p2);

        // Patient 3
        Patient p3 = Patient.builder()
                .patientCode("BN-2026-00003")
                .userAccountId(UUID.nameUUIDFromBytes("patient3".getBytes()).toString())
                .fullName("Lê Văn C")
                .dateOfBirth(LocalDate.of(1978, 11, 2))
                .status(Patient.PatientStatus.ACTIVE)
                .gender("Nam")
                .phone("0987654323")
                .email("patient3@gmail.com")
                .address("789 Đường Trần Hưng Đạo, Quận 5, TP. Hồ Chí Minh")
                .cccd("012345678903")
                .bhyt("BHYT-003")
                .bloodType("O")
                .emergencyContact("Con - Lê Thị Hải (0987654303)")
                .build();
        p3 = patientRepository.save(p3);

        // Patient 4
        Patient p4 = Patient.builder()
                .patientCode("BN-2026-00004")
                .userAccountId(UUID.nameUUIDFromBytes("patient4".getBytes()).toString())
                .fullName("Phạm Thị D")
                .dateOfBirth(LocalDate.of(2000, 7, 10))
                .status(Patient.PatientStatus.ACTIVE)
                .gender("Nữ")
                .phone("0987654324")
                .email("patient4@gmail.com")
                .address("321 Đường Cách Mạng Tháng 8, Quận 10, TP. Hồ Chí Minh")
                .cccd("012345678904")
                .bhyt("BHYT-004")
                .bloodType("AB")
                .emergencyContact("Mẹ - Nguyễn Thị Hoa (0987654304)")
                .build();
        p4 = patientRepository.save(p4);

        // Patient 5
        Patient p5 = Patient.builder()
                .patientCode("BN-2026-00005")
                .userAccountId(UUID.nameUUIDFromBytes("patient5".getBytes()).toString())
                .fullName("Hoàng Văn E")
                .dateOfBirth(LocalDate.of(1995, 9, 25))
                .status(Patient.PatientStatus.ACTIVE)
                .gender("Nam")
                .phone("0987654325")
                .email("patient5@gmail.com")
                .address("654 Đường Cộng Hòa, Quận Tân Bình, TP. Hồ Chí Minh")
                .cccd("012345678905")
                .bhyt("BHYT-005")
                .bloodType("O")
                .emergencyContact("Bố - Hoàng Văn Hùng (0987654305)")
                .build();
        p5 = patientRepository.save(p5);

        // Add 5 more patients
        for (int i = 6; i <= 10; i++) {
            Patient pi = Patient.builder()
                    .patientCode("BN-2026-0000" + i)
                    .userAccountId(UUID.nameUUIDFromBytes(("patient" + i).getBytes()).toString())
                    .fullName("Bệnh nhân F" + i)
                    .dateOfBirth(LocalDate.of(1980 + i, i, 10 + i))
                    .status(Patient.PatientStatus.ACTIVE)
                    .gender(i % 2 == 0 ? "Nam" : "Nữ")
                    .phone("098765432" + i)
                    .email("patient" + i + "@gmail.com")
                    .address("Số " + i + "0 Đường Điện Biên Phủ, Bình Thạnh, TP. Hồ Chí Minh")
                    .cccd("01234567890" + i)
                    .bhyt("BHYT-00" + i)
                    .bloodType(i % 3 == 0 ? "A" : (i % 3 == 1 ? "B" : "O"))
                    .emergencyContact("Người thân - 098765439" + i)
                    .build();
            patientRepository.save(pi);
        }

        // Seed encounters
        Encounter e1 = Encounter.builder()
                .patient(p1)
                .doctorId(1L) // BS. Nguyễn Văn An
                .reasonForVisit("Khám ngực, ho khan kéo dài 3 ngày kèm sốt nhẹ")
                .bloodPressure("120/80")
                .heartRate(80)
                .temperature(37.2)
                .weight(65.5)
                .diagnosis("Viêm họng cấp và viêm phế quản nhẹ")
                .icd10Code("J06")
                .notes("Uống nhiều nước ấm, tránh nước đá lạnh. Uống thuốc theo đơn đủ 5 ngày. Tái khám nếu sốt cao trở lại.")
                .encounterTime(LocalDateTime.now().minusDays(5))
                .build();
        encounterRepository.save(e1);

        Encounter e2 = Encounter.builder()
                .patient(p2)
                .doctorId(2L) // BS. Trần Thị Bình
                .reasonForVisit("Khám thai định kỳ tuần thứ 32")
                .bloodPressure("110/70")
                .heartRate(78)
                .temperature(36.6)
                .weight(58.0)
                .diagnosis("Thai 32 tuần, thai phát triển bình thường")
                .icd10Code("Z34")
                .notes("Bổ sung đầy đủ sắt, canxi, vitamin tổng hợp. Hạn chế vận động mạnh. Tái khám sau 2 tuần hoặc khi có dấu hiệu bất thường.")
                .encounterTime(LocalDateTime.now().minusDays(4))
                .build();
        encounterRepository.save(e2);

        Encounter e3 = Encounter.builder()
                .patient(p3)
                .doctorId(3L) // BS. Lê Văn Cường
                .reasonForVisit("Đau bụng hố chậu phải dữ dội kèm buồn nôn")
                .bloodPressure("130/85")
                .heartRate(92)
                .temperature(38.2)
                .weight(70.2)
                .diagnosis("Viêm ruột thừa cấp")
                .icd10Code("K35")
                .notes("Chỉ định nhập viện khẩn cấp, làm thủ tục phẫu thuật nội soi cắt ruột thừa.")
                .encounterTime(LocalDateTime.now().minusDays(3))
                .build();
        encounterRepository.save(e3);
    }
}
