package com.eat_and_work.auth_service.dto.event;

import java.time.LocalDateTime;

public class PasswordResetEvent {
    private Long userId;
    private String email;
    private Long tenantId;
    private LocalDateTime timestamp;

    public PasswordResetEvent() {}

    public PasswordResetEvent(Long userId, String email, Long tenantId, LocalDateTime timestamp) {
        this.userId = userId;
        this.email = email;
        this.tenantId = tenantId;
        this.timestamp = timestamp;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}