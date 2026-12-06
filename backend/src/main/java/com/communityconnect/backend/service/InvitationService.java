package com.communityconnect.backend.service;

//handles invitation creation, code lookup, expiration, and deactivation

import com.communityconnect.backend.entity.Invitation;
import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.InvitationRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Locale;

@Service
public class InvitationService {
    //bring in
    private final InvitationRepository invitationRepository;
    private final UserService userService;
    private final OrganizationService organizationService;
    private final OrganizationMembershipService membershipService;

    //what is secure random?
    //Java's SecureRandom used here to generate unpredictable values
        //also check that the code doesn't already exist
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    //constructor
    public InvitationService(
            InvitationRepository invitationRepository, UserService userService,
            OrganizationService organizationService,OrganizationMembershipService membershipService) {
        this.invitationRepository = invitationRepository;
        this.userService = userService;
        this.organizationService = organizationService;
        this.membershipService = membershipService;
    }

    //Create an invitation
    public Invitation createInvitation(
            Long organizationId,
            Long createdByUserId,
            String role,
            LocalDateTime expiresAt){
        Organization organization = organizationService.getOrganizationById(organizationId);
        User createdByUser = userService.getUserById(createdByUserId);
        String normalizedRole = role == null ? "" : role.toUpperCase(Locale.ROOT);
        if(!normalizedRole.equals("ADMIN")
                && !normalizedRole.equals("VOLUNTEER")
                && !normalizedRole.equals("MEMBER")) {
            throw new IllegalArgumentException("Invalid invitation role.");
        }
        if(expiresAt == null || !expiresAt.isAfter(LocalDateTime.now())){
            throw new IllegalArgumentException("Invitation expiration must be in the future.");
        }
        Invitation invitation = new Invitation();
        invitation.setOrganization(organization);
        invitation.setCreatedByUser(createdByUser);
        invitation.setRole(normalizedRole);
        invitation.setExpiresAt(expiresAt);
        invitation.setCode(generateUniqueCode());
        invitation.setActive(true);

        return invitationRepository.save(invitation);
    }

    //Retrieve a valid invitation using its code
    public Invitation getValidInvitation(String code){
        Invitation invitation = invitationRepository.findByCode(code.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invitation code not found."));
        if(!invitation.isActive()){
            throw new IllegalArgumentException("This invitation is no longer active.");
        }
        if(!invitation.getExpiresAt().isAfter(LocalDateTime.now())){
            throw new IllegalArgumentException("This invitation has expired.");
        }
        return invitation;
    }

    // Accept an invitation and create an active organization membership
    public void acceptInvitation(String code, Long userId) {
        Invitation invitation = getValidInvitation(code);
        membershipService.createMembership(
                userId,
                invitation.getOrganization().getId(),
                invitation.getRole(),
                "ACTIVE"
        );
    }

    // Retrieve an invitation by ID
    public Invitation getInvitationById(Long invitationId) {
        return invitationRepository.findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found with ID: " + invitationId));
    }

    //Deactivate an invitation
    public Invitation deactiveInvitation(Long invitationId){
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new IllegalArgumentException("Invitation not found with ID: " + invitationId));
        invitation.setActive(false);
        return invitationRepository.save(invitation);
    }

    //Generate a unique invitation code
    private String generateUniqueCode(){
        byte [] randomBytes = new byte[16];
        String code;
        do {
            SECURE_RANDOM.nextBytes(randomBytes);
            code = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);
        } while(invitationRepository.existsByCode(code));
        return code;
    }
}
