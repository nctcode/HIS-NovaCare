package com.hospital.identityservice.service;

import com.hospital.identityservice.domain.Role;
import com.hospital.identityservice.domain.UserAccount;
import com.hospital.identityservice.dto.AuthResponse;
import com.hospital.identityservice.dto.LoginRequest;
import com.hospital.identityservice.dto.RegisterRequest;
import com.hospital.identityservice.dto.UserRegisteredEvent;
import com.hospital.identityservice.dto.UserResponse;
import com.hospital.identityservice.messaging.UserRegisteredEventPublisher;
import com.hospital.identityservice.repository.UserAccountRepository;
import com.hospital.identityservice.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRegisteredEventPublisher eventPublisher;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UserRegisteredEventPublisher eventPublisher) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userAccountRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userAccountRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        UserAccount account = new UserAccount();
        account.setUsername(request.username());
        account.setEmail(request.email());
        account.setPassword(passwordEncoder.encode(request.password()));
        account.setRoles(request.roles());

        UserAccount savedAccount = userAccountRepository.save(account);
        log.info("[AuthService] Đăng ký thành công: username={}, roles={}", savedAccount.getUsername(), savedAccount.getRoles());

        // Nếu là PATIENT: bắn event sang patient-service để tạo hồ sơ tự động
        if (savedAccount.getRoles().contains(Role.PATIENT)) {
            try {
                UserRegisteredEvent event = new UserRegisteredEvent();
                event.setUserId(savedAccount.getId().toString());
                event.setUsername(savedAccount.getUsername());
                event.setEmail(savedAccount.getEmail());
                event.setRegisteredAt(LocalDateTime.now());
                eventPublisher.publish(event);
            } catch (Exception e) {
                log.error("[AuthService] Không thể bắn event sang patient-service: {}", e.getMessage());
            }
        }

        return new UserResponse(
                savedAccount.getId(),
                savedAccount.getUsername(),
                savedAccount.getEmail(),
                savedAccount.getRoles(),
                savedAccount.isEnabled(),
                savedAccount.getProfileId(),
                savedAccount.getCreatedAt()
        );
    }

    /**
     * Đăng nhập hỗ trợ cả email và username.
     * loginId có thể là email hoặc username – CustomUserDetailsService sẽ xử lý phân biệt.
     */
    public AuthResponse login(LoginRequest request) {
        String loginId = request.loginId();

        // Resolve username thực từ loginId (email → username)
        String resolvedUsername = resolveUsername(loginId);

        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(resolvedUsername, request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        Set<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        return new AuthResponse(token, "Bearer", userDetails.getUsername(), roles);
    }

    /**
     * Resolve loginId (email hoặc username) thành username thực để đưa vào AuthenticationManager.
     */
    private String resolveUsername(String loginId) {
        if (loginId != null && loginId.contains("@")) {
            // Là email → tìm username tương ứng
            return userAccountRepository.findByEmail(loginId)
                    .map(UserAccount::getUsername)
                    .orElse(loginId); // Nếu không tìm thấy, trả về nguyên để AuthManager throw lỗi
        }
        return loginId; // Đã là username
    }

    public UserResponse getMe() {
        String username = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        UserAccount account = userAccountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return new UserResponse(
                account.getId(),
                account.getUsername(),
                account.getEmail(),
                account.getRoles(),
                account.isEnabled(),
                account.getProfileId(),
                account.getCreatedAt()
        );
    }
}
