package com.communityconnect.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

//connects a user to an organization and stores that user's role and membership status

//Maps the class to a database table
@Entity
@Table(
        name = "organization_memberships",
        uniqueConstraints = {
                //prevents the same user from having duplicate membership records in the same organization
                @UniqueConstraint(columnNames = {"user_id", "organization_id"})
        }
)
public class OrganizationMembership {
    //Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Defines the data stored
    //Relationship to User
    @ManyToOne(fetch = FetchType.LAZY)
        //means many relationship records can reference the same user or organization
            //LAZY means the related user or organization isn't automatically loaded every time
            //you retrieve a membership
    @JoinColumn(name = "user_id", nullable = false)
        //identifies the foreign key column
    private User user;

    //Relationship to Organization
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    //Membership information
    @Column(nullable = false, length = 30)
    private String role;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "joined_at")
    private LocalDateTime joinedAt;

    //Timestamps
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    //Required by JPA
    public OrganizationMembership(){}

    //Automatically set timestamps
    //runs before a new record is inserted
    @PrePersist
    protected void onCreate(){
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    //runs before an existing record is updated
    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
