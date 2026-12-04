package com.communityconnect.backend.dto;

//controls the information returned about an invitation

import java.time.LocalDateTime;

public class InvitationResponse {
    private Long id;
    private Long organizationId;
    private Long createdByUserId;
    private String code;
    private String role;
    private LocalDateTime expiresAt;
    private boolean active;
    private LocalDateTime createdAt;

    public InvitationResponse() {}

    public InvitationResponse(Long id, Long organizationId,
                              Long createdByUserId, String code,
                              String role, LocalDateTime expiresAt,
                              boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.organizationId = organizationId;
        this.createdByUserId = createdByUserId;
        this.code = code;
        this.role = role;
        this.expiresAt = expiresAt;
        this.active = active;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(Long createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
