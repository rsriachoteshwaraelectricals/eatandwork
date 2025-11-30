package com.eat_and_work.auth_service.controller;


import com.eat_and_work.auth_service.dto.request.LoginRequest;
import com.eat_and_work.auth_service.dto.request.RegisterRequest;
import com.eat_and_work.auth_service.dto.request.ResetPasswordRequest;
import com.eat_and_work.auth_service.dto.request.VerifyEmailRequest;
import com.eat_and_work.auth_service.dto.response.AuthResponse;
import com.eat_and_work.auth_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/send-verification")
    public ResponseEntity<String> sendVerification(@RequestBody Map<String, String> body) {
        authService.sendVerificationEmail(body.get("email"));
        return ResponseEntity.ok("Verification OTP sent");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<AuthResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return ResponseEntity.ok(authService.verifyEmail(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestBody Map<String, String> body) {
        authService.sendPasswordResetOtp(body.get("email"));
        return ResponseEntity.ok("Password reset OTP sent to email");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<AuthResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authService.resetPassword(request));
    }
}