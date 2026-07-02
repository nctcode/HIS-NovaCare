package com.hospital.identityservice.security;

import com.hospital.identityservice.domain.UserAccount;
import com.hospital.identityservice.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public CustomUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    /**
     * Tìm user bằng username hoặc email (hỗ trợ đăng nhập linh hoạt).
     * Spring Security gọi method này với giá trị loginId.
     */
    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        // Ưu tiên tìm bằng email nếu có dấu '@', ngược lại dùng username
        UserAccount account;
        if (loginId != null && loginId.contains("@")) {
            account = userAccountRepository.findByEmail(loginId)
                    .orElseThrow(() -> new UsernameNotFoundException("Email không tồn tại: " + loginId));
        } else {
            account = userAccountRepository.findByUsername(loginId)
                    .orElseThrow(() -> new UsernameNotFoundException("Username không tồn tại: " + loginId));
        }

        String[] authorities = account.getRoles().stream()
                .map(role -> "ROLE_" + role.name())
                .toArray(String[]::new);

        return User.withUsername(account.getUsername())
                .password(account.getPassword())
                .disabled(!account.isEnabled())
                .authorities(authorities)
                .build();
    }
}
