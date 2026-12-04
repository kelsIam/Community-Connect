package com.communityconnect.backend.dto;

//receives user ID, org ID, role, and status when creating a membership

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class MembershipRequest {
    //user and organization become userId and organizationId
        //when someone creates a membership through the API, they don't need to submit entire user and org objects
        //they only need to provide userId and orgId
        //OrgMembershipService retrieves those actual entities through getUserById() and getOrgById()
        //it assigns those objects to membership through setUser() and setOrg()
        //DTO uses IDs while entity uses object relationships (standard way to handle relationships in a REST API)

    //ensures the IDs exist in the request
    @NotNull(message = "User ID is required.")
    //prevents invalid IDs such as zero or negative numbers
    @Positive(message = "User ID must be positive.")
    private Long userId;

    @NotNull(message = "Organization ID is required.")
    @Positive(message = "Organization ID must be positive.")
    private Long organizationId;

    @NotBlank(message = "Membership role is required.")
    //restricts roles and statuses to the values supported by your service
    @Pattern(
            //(?i) makes the validation case-insensitive, so admin and ADMIN both pass
            regexp = "(?i)ADMIN|VOLUNTEER|MEMBER",
            message = "Role must be ADMIN, VOLUNTEER, or MEMBER."
    )
    private String role;

    @NotBlank(message = "Membership status is required.")
    @Pattern(
            regexp = "(?i)PENDING|ACTIVE|INACTIVE",
            message = "Status must be PENDING, ACTIVE, or INACTIVE."
    )
    private String status;

    public MembershipRequest(){}

    public MembershipRequest(Long userId, Long organizationId, String role, String status) {
        this.userId = userId;
        this.organizationId = organizationId;
        this.role = role;
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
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
}
