package com.communityconnect.backend.controller;

//connects the DTOs to existing OrganizationMembershipService

import com.communityconnect.backend.dto.MembershipRequest;
import com.communityconnect.backend.dto.MembershipResponse;
import com.communityconnect.backend.dto.UpdateMembershipRoleRequest;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.service.OrganizationMembershipService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//tells Spring this class handles HTTP requests and returns data (typically JSON)
@RestController
//establishes the base URL for all endpoints in this controller
@RequestMapping("/api/memberships") //what does this do again?
public class MembershipController {
    private final OrganizationMembershipService membershipService;

    //constructor
    public MembershipController(OrganizationMembershipService membershipService){
        this.membershipService = membershipService;
    }

    //implement these endpoints:
        //POST /api/memberships -- create a membership
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipResponse createMembership(@Valid @RequestBody MembershipRequest request){
        //create new membership
        OrganizationMembership membership = membershipService.createMembership(
                request.getUserId(),
                request.getOrganizationId(),
                request.getRole(),
                request.getStatus()
        );

        //return new membershipResponse using savedMembership and get methods from membershipResponse
        return toMembershipResponse(membership);
    }

        //GET /api/memberships -- retrieve all memberships
    @GetMapping
    public List<MembershipResponse> getAllMemberships(){
        return membershipService.getAllMemberships()
                .stream()
                .map(this::toMembershipResponse)
                .toList();
    }

        //GET /api/memberships/{id} -- retrieve a specific membership
    @GetMapping("{id}")
    public MembershipResponse getMembershipById(@PathVariable Long id){
        OrganizationMembership membership = membershipService.getMembershipById(id);
        return toMembershipResponse(membership);
    }

        //GET /api/memberships/user/{userId} -- retrieve memberships for a user
    @GetMapping("/user/{userId}")
    public List<MembershipResponse> getMembershipsByUser(@PathVariable Long userId){
        return membershipService.getMembershipsByUser(userId)
                .stream()
                .map(this::toMembershipResponse)
                .toList();
    }

        //GET /api/memberships/organization/{organizationId} -- retrieve memberships for an organization
    @GetMapping("/organization/{organizationId}")
    public List<MembershipResponse> getMembershipsByOrganization(@PathVariable Long organizationId){
        return membershipService.getMembershipsByOrganization(organizationId)
                .stream()
                .map(this::toMembershipResponse)
                .toList();
    }

        //PUT /api/memberships/{id}/role -- update a membership's role
    @PutMapping("/{id}/role")
    public MembershipResponse updateMembershipRole(@PathVariable Long id, @Valid @RequestBody UpdateMembershipRoleRequest request){
        //initialize updatedMembership var with MembershipService's updateMembership method
        OrganizationMembership membership = membershipService.updateRole(id, request.getRole());
        //return new membershipResponse
        return toMembershipResponse(membership);
    }

        //DELETE /api/memberships/{id} -- leave an organization (deactivate membership)
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leaveOrganization(@PathVariable Long id){
        //use MembershipService deactivating method
        membershipService.leaveOrganization(id);
    }

    //convert Membership entity into MembershipResponseDTO
    private MembershipResponse toMembershipResponse(OrganizationMembership membership){
        return new MembershipResponse(
                membership.getId(),
                membership.getUser().getId(),
                membership.getOrganization().getId(),
                membership.getRole(),
                membership.getStatus(),
                membership.getJoinedAt(),
                membership.getCreatedAt(),
                membership.getUpdatedAt()
        );
    }
}
