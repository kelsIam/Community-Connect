package com.communityconnect.backend.controller;

//exposes invitation operations through HTTP endpoints

import com.communityconnect.backend.dto.InvitationRequest;
import com.communityconnect.backend.dto.InvitationResponse;
import com.communityconnect.backend.entity.Invitation;
import com.communityconnect.backend.service.InvitationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    private final InvitationService invitationService;

    public InvitationController(InvitationService invitationService){
        this.invitationService = invitationService;
    }

    //planned endpoints: these correspond to functionality already implemented in InvitationService
        //POST /api/invitations -- create an invitation
    @PostMapping
    //what is ResponseEntity?
        //a Spring class that lets a controller control the entire HTTP response: the response body, status code, headers
    public ResponseEntity<InvitationResponse> createInvitation (@Valid @RequestBody InvitationRequest request){
        Invitation invitation = invitationService.createInvitation(
                request.getOrganizationId(),
                request.getCreatedByUserId(),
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

        //DELETE /api/invitations/{id}  --deactivate an invitation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateInvitation(@PathVariable Long id){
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
