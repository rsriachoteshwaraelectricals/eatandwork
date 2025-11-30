package com.eat_and_work.auth_service.dto.response;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String fullName,
        String email,
        String role,
        Long tenantId,
        String avatarUrl
) {}