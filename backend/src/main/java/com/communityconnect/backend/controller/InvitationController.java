package com.communityconnect.backend.controller;

//exposes invitation operations through HTTP endpoints

import com.communityconnect.backend.dto.InvitationRequest;
import com.communityconnect.backend.dto.InvitationResponse;
import com.communityconnect.backend.entity.Invitation;
import com.communityconnect.backend.service.InvitationService;
import com.communityconnect.backend.service.OrganizationMembershipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    private final InvitationService invitationService;
    private final OrganizationMembershipService membershipService;

    public InvitationController(InvitationService invitationService, OrganizationMembershipService membershipService){
        this.invitationService = invitationService;
        this.membershipService = membershipService;
    }

    //planned endpoints: these correspond to functionality already implemented in InvitationService
        //POST /api/invitations -- create an invitation
    @PostMapping
    //what is ResponseEntity?
        //a Spring class that lets a controller control the entire HTTP response: the response body, status code, headers
    public ResponseEntity<InvitationResponse> createInvitation (@Valid @RequestBody InvitationRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        //verify that the current user is an active org admin
        membershipService.requireOrganizationAdmin(userId, request.getOrganizationId());
        //use the authenticated user's ID as the invitation creator
        Invitation invitation = invitationService.createInvitation(
                request.getOrganizationId(),
                userId,
                request.getRole(),
                request.getExpiresAt()
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toInvitationResponse(invitation));
    }

    //GET /api/invitations/code/{code} --retrieve and validate an invitation code
    @GetMapping("/code/{code}")
    public InvitationResponse getValidInvitation (@PathVariable String code){
        Invitation invitation = invitationService.getValidInvitation(code);
        return toInvitationResponse(invitation);
    }

    // Accept an invitation using the authenticated user's account
        //user's identity comes from their JWT
    @PostMapping("/accept/{code}")
    @ResponseStatus(HttpStatus.CREATED)
    public void acceptInvitation(@PathVariable String code) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        invitationService.acceptInvitation(code, userId);
    }

    //DELETE /api/invitations/{id}  --deactivate an invitation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateInvitation(@PathVariable Long id){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        //retrieve the invitation to identity its organization
        Invitation invitation = invitationService.getInvitationById(id);
        Long organizationId = invitation.getOrganization().getId();
        //only an active org admin can deactivate it
        membershipService.requireOrganizationAdmin(userId, organizationId);
        invitationService.deactiveInvitation(id);
        return ResponseEntity.noContent().build();
    }

    //Convert invitation entity into InvitationResponseDTO
    private InvitationResponse toInvitationResponse(Invitation invitation){
        return new InvitationResponse(
                invitation.getId(),
                invitation.getOrganization().getId(),
                invitation.getCreatedByUser().getId(),
                invitation.getCode(),
                invitation.getRole(),
                invitation.getExpiresAt(),
                invitation.isActive(),
                invitation.getCreatedAt()
        );
    }
}
