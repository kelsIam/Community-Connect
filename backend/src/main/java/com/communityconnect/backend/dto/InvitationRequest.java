package com.communityconnect.backend.dto;

//receives orgId, creator userId, role, and expiration date

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public class InvitationRequest {
    @NotNull(message = "Organization ID is required.")
    @Positive(message = "Organization ID must be positive.")
    private Long organizationId;

    @NotNull(message = "Creator user ID is required.")
    @Positive(message = "Creator user ID must be positive.")
    private Long createdByUserId;

    @NotNull(message = "Invitation role is required.")
    @Pattern(
            regexp = "(?i)ADMIN|VOLUNTEER|MEMBER",
            message = "Role must be ADMIN, VOLUNTEER, or MEMBER."
    )
    private String role;

    @NotNull(message = "Expiration date is required.")
    @Future(message = "Expiration date must be in the future.")
    private LocalDateTime expiresAt;

    public InvitationRequest() {}

    public InvitationRequest(Long organizationId, Long createdByUserId,
                             String role, LocalDateTime expiresAt) {
        this.organizationId = organizationId;
        this.createdByUserId = createdByUserId;
        this.role = role;
        this.expiresAt = expiresAt;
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
}
