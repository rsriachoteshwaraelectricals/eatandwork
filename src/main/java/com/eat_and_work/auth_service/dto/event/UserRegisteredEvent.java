package com.eat_and_work.auth_service.dto.event;

import java.time.LocalDateTime;

public class UserRegisteredEvent {
    private Long userId;
    private String fullName;
    private String email;
    private String mobile;
    private Long tenantId;
    private String role;
    private String avatarUrl;
    private LocalDateTime timestamp;

    public UserRegisteredEvent() {}

    public UserRegisteredEvent(Long userId, String fullName, String email, String mobile, Long tenantId, String role, String avatarUrl, LocalDateTime timestamp) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
        this.tenantId = tenantId;
        this.role = role;
        this.avatarUrl = avatarUrl;
        this.timestamp = timestamp;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public Long getTenantId() { return tenantId; }
    public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}