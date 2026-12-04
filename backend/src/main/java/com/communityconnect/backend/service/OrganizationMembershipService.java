package com.communityconnect.backend.service;

//handles the relationship between users and organizations
    //retrieves the actual User and Organization objects before creating a membership
    //JPA then manages their foreign key relationships
//enforces our agreed-upon role and status values
    //role and status values are validated against our allowed values
//these methods provide the basic operations, they don't yet verify whether the person making the change has permission to do so. That will come in later authorization work.

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.OrganizationMembershipRepository;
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

    //user roles
    private static final Set<String> ALLOWED_ROLES =
            Set.of("ADMIN", "VOLUNTEER", "MEMBER");

    //user statuses
    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PENDING", "ACTIVE", "INACTIVE");

    //constructor for all three variables
    public OrganizationMembershipService(
            OrganizationMembershipRepository membershipRepository,
            UserService userService,
            OrganizationService organizationService) {
        this.membershipRepository = membershipRepository;
        this.userService = userService;
        this.organizationService = organizationService;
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
