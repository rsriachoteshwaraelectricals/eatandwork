package com.eat_and_work.auth_service.service;


import com.eat_and_work.auth_service.dto.request.LoginRequest;
import com.eat_and_work.auth_service.dto.request.RegisterRequest;
import com.eat_and_work.auth_service.dto.request.ResetPasswordRequest;
import com.eat_and_work.auth_service.dto.request.VerifyEmailRequest;
import com.eat_and_work.auth_service.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    void sendVerificationEmail(String email);
    AuthResponse verifyEmail(VerifyEmailRequest request);
    void sendPasswordResetOtp(String email);
    AuthResponse resetPassword(ResetPasswordRequest request);
}