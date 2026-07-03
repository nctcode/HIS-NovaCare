package com.hospital.identityservice.config;

import com.hospital.identityservice.domain.Role;
import com.hospital.identityservice.domain.StaffProfile;
import com.hospital.identityservice.domain.UserAccount;
import com.hospital.identityservice.repository.StaffProfileRepository;
import com.hospital.identityservice.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final StaffProfileRepository staffProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        seedAdmin();
        seedStaffAndPatients();
    }

    private void seedAdmin() {
        Optional<UserAccount> adminOpt = userAccountRepository.findByUsername("admin");
        if (adminOpt.isPresent()) {
            UserAccount admin = adminOpt.get();
            admin.setEmail("admin@novacare.vn");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(Role.ADMIN));
            log.info("[DatabaseSeeder] Đã cập nhật tài khoản admin (email: admin@novacare.vn)");
        } else {
            UserAccount admin = new UserAccount();
            admin.setUsername("admin");
            admin.setEmail("admin@novacare.vn");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRoles(Set.of(Role.ADMIN));
            userAccountRepository.save(admin);
            log.info("[DatabaseSeeder] Đã tạo mới tài khoản admin (username: admin, password: admin123)");
        }
    }

    private void seedStaffAndPatients() {
        // Seed 8 demo accounts as requested
        seedStaff("doctor", "doctor@novacare.vn", "123456", Role.DOCTOR, "BS. Nguyễn Văn An", "CC-2020-999", "Nội khoa", "P201", "0999888777", LocalDate.of(1980, 1, 1));
        seedStaff("nurse", "nurse@novacare.vn", "123456", Role.NURSE, "ĐD. Trần Thị Hương", "CC-2020-998", "Ngoại khoa", "P102", "0999888776", LocalDate.of(1985, 1, 1));
        seedStaff("reception", "reception@novacare.vn", "123456", Role.RECEPTIONIST, "Lễ tân Lê Văn Bình", "CC-2020-997", "Lễ tân", "Sảnh T1", "0999888775", LocalDate.of(1990, 1, 1));
        seedStaff("pharmacist", "pharmacist@novacare.vn", "123456", Role.PHARMACIST, "DS. Phạm Thị Lan", "CC-2020-996", "Nhà thuốc", "Kho Dược", "0999888774", LocalDate.of(1987, 1, 1));
        seedStaff("accountant", "accountant@novacare.vn", "123456", Role.ACCOUNTANT, "KT. Hoàng Văn Tài", "CC-2020-995", "Kế toán", "Phòng Tài chính", "0999888773", LocalDate.of(1989, 1, 15));
        seedStaff("labtech", "labtech@novacare.vn", "123456", Role.LAB_TECH, "KTV. Ngô Thị Mỹ", "CC-2020-994", "Xét nghiệm", "Phòng Lab", "0999888772", LocalDate.of(1992, 1, 1));
        seedStaff("radiologytech", "radiologytech@novacare.vn", "123456", Role.RADIOLOGY_TECH, "KTV CĐHA. Lê Quang", "CC-2020-993", "Chẩn đoán hình ảnh", "Phòng X-Quang", "0999888771", LocalDate.of(1991, 5, 20));
        seedStaff("radiologist", "radiologist@novacare.vn", "123456", Role.RADIOLOGIST, "BS CĐHA. Trần Tuyết", "CC-2020-992", "Chẩn đoán hình ảnh", "Phòng Đọc Phim", "0999888770", LocalDate.of(1984, 10, 10));

        // Seed Patient account
        Optional<UserAccount> patientOpt = userAccountRepository.findByUsername("patient");
        if (patientOpt.isPresent()) {
            UserAccount pat = patientOpt.get();
            pat.setEmail("patient@novacare.vn");
            pat.setPassword(passwordEncoder.encode("123456"));
            pat.setRoles(Set.of(Role.PATIENT));
            log.info("[DatabaseSeeder] Đã cập nhật tài khoản bệnh nhân demo (email: patient@novacare.vn)");
        } else {
            UserAccount pat = new UserAccount();
            pat.setId(UUID.nameUUIDFromBytes("patient".getBytes()));
            pat.setUsername("patient");
            pat.setEmail("patient@novacare.vn");
            pat.setPassword(passwordEncoder.encode("123456"));
            pat.setRoles(Set.of(Role.PATIENT));
            userAccountRepository.save(pat);
            log.info("[DatabaseSeeder] Đã tạo mới tài khoản bệnh nhân demo (username: patient, password: 123456)");
        }

        // Additional doctors & resources for full demo capability
        seedStaff("doctor1", "an.nv@novacare.vn", "Password123", Role.DOCTOR, "BS. Nguyễn Văn An", "CC-2020-001", "Tim mạch", "P201", "0912345678", LocalDate.of(1980, 5, 12));
        seedStaff("doctor2", "binh.tt@novacare.vn", "Password123", Role.DOCTOR, "BS. Trần Thị Bình", "CC-2020-002", "Sản khoa", "P301", "0912345679", LocalDate.of(1985, 3, 20));
        seedStaff("doctor3", "cuong.lv@novacare.vn", "Password123", Role.DOCTOR, "BS. Lê Văn Cường", "CC-2020-003", "Ngoại khoa", "P101", "0912345680", LocalDate.of(1978, 11, 2));
        seedStaff("doctor4", "dung.pt@novacare.vn", "Password123", Role.DOCTOR, "BS. Phạm Thị Dung", "CC-2020-004", "Nhi khoa", "P201", "0912345681", LocalDate.of(1988, 7, 15));
        seedStaff("doctor5", "minh.hv@novacare.vn", "Password123", Role.DOCTOR, "BS. Hoàng Văn Minh", "CC-2020-005", "Nội khoa", "P202", "0912345682", LocalDate.of(1982, 9, 25));

        seedStaff("nurse1", "thao.nt@novacare.vn", "Password123", Role.NURSE, "ĐD. Nguyễn Thị Thảo", "CC-2021-011", "Nội khoa", "P102", "0912345683", LocalDate.of(1990, 8, 10));
        seedStaff("nurse2", "nam.lv@novacare.vn", "Password123", Role.NURSE, "ĐD. Lê Văn Nam", "CC-2021-012", "Ngoại khoa", "P103", "0912345684", LocalDate.of(1992, 12, 5));

        seedStaff("receptionist1", "hai.pm@novacare.vn", "Password123", Role.RECEPTIONIST, "LT. Phạm Minh Hải", "CC-2022-021", "Lễ tân", "Sảnh T1", "0912345685", LocalDate.of(1995, 4, 18));
        seedStaff("receptionist2", "hoa.tt@novacare.vn", "Password123", Role.RECEPTIONIST, "LT. Trần Thị Hoa", "CC-2022-022", "Lễ tân", "Sảnh T1", "0912345686", LocalDate.of(1996, 6, 22));

        seedStaff("pharmacist1", "lan.nt@novacare.vn", "Password123", Role.PHARMACIST, "DS. Nguyễn Thị Lan", "CC-2020-031", "Nhà thuốc", "Kho Dược", "0912345687", LocalDate.of(1987, 10, 30));
        seedStaff("accountant1", "huy.tq@novacare.vn", "Password123", Role.ACCOUNTANT, "KT. Trần Quang Huy", "CC-2023-041", "Kế toán", "Phòng Tài chính", "0912345688", LocalDate.of(1989, 1, 15));

        for (int i = 1; i <= 10; i++) {
            String username = "patient" + i;
            String email = username + "@gmail.com";
            Optional<UserAccount> patOpt = userAccountRepository.findByUsername(username);
            if (patOpt.isPresent()) {
                UserAccount pat = patOpt.get();
                pat.setEmail(email);
                pat.setPassword(passwordEncoder.encode("Password123"));
                pat.setRoles(Set.of(Role.PATIENT));
                log.info("[DatabaseSeeder] Đã cập nhật tài khoản bệnh nhân: {}", username);
            } else {
                UserAccount pat = new UserAccount();
                pat.setId(UUID.nameUUIDFromBytes(username.getBytes()));
                pat.setUsername(username);
                pat.setEmail(email);
                pat.setPassword(passwordEncoder.encode("Password123"));
                pat.setRoles(Set.of(Role.PATIENT));
                userAccountRepository.save(pat);
                log.info("[DatabaseSeeder] Đã tạo mới tài khoản bệnh nhân: {}", username);
            }
        }
    }

    private void seedStaff(String username, String email, String password, Role role, String fullName, 
                           String license, String department, String roomId, String phone, LocalDate dob) {
        Optional<UserAccount> accountOpt = userAccountRepository.findByUsername(username);
        UserAccount account;
        if (accountOpt.isPresent()) {
            account = accountOpt.get();
            account.setEmail(email);
            account.setPassword(passwordEncoder.encode(password));
            account.setRoles(Set.of(role));
            log.info("[DatabaseSeeder] Đã cập nhật thông tin tài khoản nhân viên: {}", username);
        } else {
            account = new UserAccount();
            account.setUsername(username);
            account.setEmail(email);
            account.setPassword(passwordEncoder.encode(password));
            account.setRoles(Set.of(role));
            account = userAccountRepository.save(account);
            log.info("[DatabaseSeeder] Đã tạo mới tài khoản nhân viên: {}", username);
        }

        StaffProfile profile;
        if (account.getProfileId() != null) {
            profile = staffProfileRepository.findById(account.getProfileId())
                    .orElseGet(() -> new StaffProfile());
        } else {
            profile = new StaffProfile();
        }
        profile.setUserAccount(account);
        profile.setFullName(fullName);
        profile.setPractitionerLicense(license);
        profile.setDepartment(department);
        profile.setRoomId(roomId);
        profile.setPhone(phone);
        profile.setDateOfBirth(dob);
        profile.setStartDate(LocalDate.now().minusYears(2));
        profile.setActive(true);
        profile = staffProfileRepository.save(profile);

        account.setProfileId(profile.getId());
        log.info("[DatabaseSeeder] Đã seed/cập nhật thông tin profile nhân viên: {} ({})", fullName, role);
    }
}
