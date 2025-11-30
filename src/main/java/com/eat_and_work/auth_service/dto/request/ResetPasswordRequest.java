package com.eat_and_work.auth_service.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
    @NotBlank String email,
    @NotBlank String otp,
    @NotBlank String newPassword
) {}