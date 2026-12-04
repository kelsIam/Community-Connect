package com.communityconnect.backend.dto;

//receives a new role when changing someone's role

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateMembershipRoleRequest {

    //DTO doesn't need userID, orgID, timestamps, or status since the membershipID is already provided in the URL

    @NotBlank(message = "Membership role is required.")
    @Pattern(
            regexp = "(?i)ADMIN|VOLUNTEER|MEMBER",
            message = "Role must be ADMIN, VOLUNTEER, or MEMBER."
    )
    private String role;

    public UpdateMembershipRoleRequest() {}

    public UpdateMembershipRoleRequest(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}