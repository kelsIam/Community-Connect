package com.communityconnect.backend.service;

//handles the relationship between users and organizations
    //retrieves the actual User and Organization objects before creating a membership
    //JPA then manages their foreign key relationships
//enforces our agreed-upon role and status values
    //role and status values are validated against our allowed values
//these methods provide the basic operations, they don't yet verify whether the person making the change has permission to do so. That will come in later authorization work.

import com.communityconnect.backend.dto.OrganizationRequest;
import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.OrganizationMembershipRepository;
import com.communityconnect.backend.repository.OrganizationRepository;
import com.communityconnect.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OrganizationMembershipService {
    //bring in OrgMembershipRepository, UserService, and OrgService
    private final OrganizationMembershipRepository membershipRepository;
    private final UserService userService;
    private final OrganizationService organizationService;
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    //user roles
    private static final Set<String> ALLOWED_ROLES =
            Set.of("ADMIN", "VOLUNTEER", "MEMBER");

    //user statuses
    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PENDING", "ACTIVE", "INACTIVE");

    //constructor for all three variables
    public OrganizationMembershipService(
            OrganizationMembershipRepository membershipRepository, UserService userService,
            OrganizationService organizationService, UserRepository userRepository,
            OrganizationRepository organizationRepository) {
        this.membershipRepository = membershipRepository;
        this.userService = userService;
        this.organizationService = organizationService;
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    //Retrieve all memberships
    public List<OrganizationMembership> getAllMemberships(){
        return membershipRepository.findAll();
    }

    //Retrieve memberships belonging to a user
    public List<OrganizationMembership> getMembershipsByUser(Long userId){
        User user = userService.getUserById(userId);
        return membershipRepository.findByUser(user);
    }

    //Retrieve memberships belonging to an organization
    public List<OrganizationMembership> getMembershipsByOrganization(Long orgId){
        Organization organization = organizationService.getOrganizationById(orgId);
        return membershipRepository.findByOrganization(organization);
    }

    //Retrieve a membership by ID
    public OrganizationMembership getMembershipById(Long id){
        return membershipRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership not found with ID: " + id
                ));
    }

    //retrieve active membership
        //confirms user and org exist, confirms user has membership, rejects inactive/pending memberships,
        // returns membership so we can inspect its role
    public OrganizationMembership getActiveMembership(Long userId, Long organizationId){
        OrganizationMembership membership = membershipRepository.findByUserAndOrganization(
                userRepository.findById(userId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found.")),
                organizationRepository.findById(organizationId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization not found."))
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                "You are not a member of this organization."));

        if(!"ACTIVE".equalsIgnoreCase(membership.getStatus())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your organization membership is not active.");
        }
        return membership;
    }

    //admin only authorization check
        //checks if user has membership in org, if membership is active, and that their role is ADMIN
        //checking the role on the membership not the user account
    public OrganizationMembership requireOrganizationAdmin(Long userId, Long organizationId) {
        OrganizationMembership membership = getActiveMembership(userId, organizationId);

        if (!"ADMIN".equalsIgnoreCase(membership.getRole())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You must be an organization admin to perform this action.");
        }

        return membership;
    }

    //Validate role
    private void validateRole(String role){
        if(role == null || !ALLOWED_ROLES.contains(role.toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Invalid membership role.");
        }
    }

    //Validate status
    private void validateStatus(String status){
        if(status == null || !ALLOWED_STATUSES.contains(status.toUpperCase(Locale.ROOT))) {
            throw new IllegalArgumentException("Invalid membership status.");
        }
    }

    //Create a membership
        //prevent duplicate memberships before saving
    public OrganizationMembership createMembership(
            Long userId,
            Long orgId,
            String role,
            String status){
        //get user to connect membership with
        User user = userService.getUserById(userId);

        //get organization to connect to user
        Organization organization = organizationService.getOrganizationById(orgId);

        //validate role and status
        validateRole(role);
        validateStatus(status);

        //normalize role and status
        role = role.toUpperCase(Locale.ROOT);
        status = status.toUpperCase(Locale.ROOT);

        //check if membership exists
        if(membershipRepository.existsByUserAndOrganization(user, organization)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already has a membership in this organization.");
        }

        //if membership does not exist
        OrganizationMembership membership = new OrganizationMembership();
        membership.setUser(user);
        membership.setOrganization(organization);
        membership.setRole(role);
        membership.setStatus(status);

        //check if membership status is active
        if("ACTIVE".equals(status)){
            membership.setJoinedAt(LocalDateTime.now());
        }

        return membershipRepository.save(membership);
    }

    //Update a membership's role
        //a user leaving an org becomes INACTIVE
        //their account and membership history remain intact
    public OrganizationMembership updateRole(Long membershipId, String role){
        validateRole(role);
        role = role.toUpperCase(Locale.ROOT);
        OrganizationMembership membership = getMembershipById(membershipId);
        //prevents role changes on memberships that aren't active
        if (!"ACTIVE".equalsIgnoreCase(membership.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot change the role of an inactive or pending membership."
            );
        }
        membership.setRole(role);
        return membershipRepository.save(membership);
    }

    //Deactivate a membership
    public OrganizationMembership leaveOrganization(Long membershipId){
        OrganizationMembership membership = getMembershipById(membershipId);
        membership.setStatus("INACTIVE");
        return membershipRepository.save(membership);
    }
}
