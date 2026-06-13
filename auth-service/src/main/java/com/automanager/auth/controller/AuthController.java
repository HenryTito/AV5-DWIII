package com.automanager.auth.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.automanager.auth.dto.AuthDtos.LoginRequest;
import com.automanager.auth.dto.AuthDtos.RefreshRequest;
import com.automanager.auth.dto.AuthDtos.TokenResponse;
import com.automanager.auth.dto.AuthDtos.TokenValidationResponse;
import com.automanager.auth.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/validate")
    public TokenValidationResponse validate(@RequestBody RefreshRequest request) {
        return authService.validate(request.token());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }
}