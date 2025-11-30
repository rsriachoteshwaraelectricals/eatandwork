package com.eat_and_work.auth_service.dto.event;

import java.time.LocalDateTime;

public class EmailVerifiedEvent {
    private Long userId;
    private String email;
    private Long tenantId;
    private LocalDateTime timestamp = LocalDateTime.now();

    public EmailVerifiedEvent() {}

    public EmailVerifiedEvent(Long userId, String email, Long tenantId, LocalDateTime timestamp) {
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

    public static EmailVerifiedEventBuilder builder() {
        return new EmailVerifiedEventBuilder();
    }

    public static class EmailVerifiedEventBuilder {
        private Long userId;
        private String email;
        private Long tenantId;
        private LocalDateTime timestamp = LocalDateTime.now();

        EmailVerifiedEventBuilder() {}

        public EmailVerifiedEventBuilder userId(Long userId) { this.userId = userId; return this; }
        public EmailVerifiedEventBuilder email(String email) { this.email = email; return this; }
        public EmailVerifiedEventBuilder tenantId(Long tenantId) { this.tenantId = tenantId; return this; }
        public EmailVerifiedEventBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public EmailVerifiedEvent build() {
            return new EmailVerifiedEvent(userId, email, tenantId, timestamp);
        }
    }
}