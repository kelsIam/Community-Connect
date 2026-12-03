package com.communityconnect.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

//manages invitation codes that organization admins generate for people to join their organizations
//the code is unique but reusable by multiple people

@Entity
@Table(name = "invitations")
public class Invitation {
    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relationship to Organization
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    // User who created the invitation
        //records which user generated the code
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdByUser;

    // Invitation information
    @Column(nullable = false, unique = true, length = 100)
    private String code;

    @Column(nullable = false, length = 30)
    private String role;

    //determines when the code becomes invalid
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    //lets an admin deactivate a code before it expires
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    // Timestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Required by JPA
    public Invitation() {
    }

    // Automatically set timestamp
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public User getCreatedByUser() {
        return createdByUser;
    }

    public void setCreatedByUser(User createdByUser) {
        this.createdByUser = createdByUser;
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
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
