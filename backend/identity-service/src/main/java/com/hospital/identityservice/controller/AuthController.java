package com.hospital.identityservice.controller;

import com.hospital.identityservice.dto.AuthResponse;
import com.hospital.identityservice.dto.LoginRequest;
import com.hospital.identityservice.dto.RegisterRequest;
import com.hospital.identityservice.dto.UserResponse;
import com.hospital.identityservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @org.springframework.web.bind.annotation.GetMapping("/me")
    public UserResponse getMe() {
        return authService.getMe();
    }
}
