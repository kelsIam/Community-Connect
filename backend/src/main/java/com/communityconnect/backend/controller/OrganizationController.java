package com.communityconnect.backend.controller;

import com.communityconnect.backend.dto.OrganizationRequest;
import com.communityconnect.backend.dto.OrganizationResponse;
import com.communityconnect.backend.dto.UpdateOrgProfileRequest;
import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.service.OrganizationMembershipService;
import com.communityconnect.backend.service.OrganizationService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//tells Spring this class handles HTTP requests and returns data (typically JSON)
@RestController
//establishes the base URL for all endpoints in this controller
@RequestMapping("/api/organizations") //what does this do again?
public class OrganizationController {
    private final OrganizationService organizationService;
    private final OrganizationMembershipService membershipService;

    //constructor
    public OrganizationController(OrganizationService organizationService,
                                  OrganizationMembershipService membershipService){
        this.organizationService = organizationService;
        this.membershipService = membershipService;
    }

    //retrieving all organizations
    @GetMapping
    public List<OrganizationResponse> getAllOrganizations() {
        return organizationService.getAllOrganizations()
                .stream()
                .map(this::toOrganizationResponse)
                .toList();
    }

    //retrieving org
    @GetMapping("{id}")
    public OrganizationResponse getOrganizationById(@PathVariable Long id){
        Organization organization = organizationService.getOrganizationById(id);
        return toOrganizationResponse(organization);
    }

    //creating/registering org
    @Transactional
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationResponse createOrganization(@Valid @RequestBody OrganizationRequest request){
        //create a new org
        Organization organization = new Organization();
        //set fields in orgResponse
        organization.setName(request.getName());
        organization.setDescription(request.getDescription());
        organization.setEmail(request.getEmail());
        organization.setPhone(request.getPhone());
        organization.setLogoUrl(request.getLogoUrl());
        organization.setWebsiteUrl(request.getWebsiteUrl());
        organization.setAddressLine1(request.getAddressLine1());
        organization.setAddressLine2(request.getAddressLine2());
        organization.setCity(request.getCity());
        organization.setState(request.getState());
        organization.setPostalCode(request.getPostalCode());
        organization.setCountry(request.getCountry());

        //create saved org from orgService's saveOrg method, param = org
        Organization savedOrganization = organizationService.saveOrganization(organization);
        //creates the org and its creator's admin membership in the same transaction
        membershipService.createMembership(
                getCurrentUserId(),
                savedOrganization.getId(),
                "ADMIN",
                "ACTIVE"
        );

        //return new UserResponse using savedOrg and get methods from orgResponse
        return toOrganizationResponse(savedOrganization);
    }

    //updating org
    @PutMapping("/{id}")
    public OrganizationResponse updatedOrganizationProfile(@PathVariable Long id, @Valid @RequestBody UpdateOrgProfileRequest request){
        //protect org updates
        membershipService.requireOrganizationAdmin(
                getCurrentUserId(),
                id
        );
        //initialize updatedOrg var with OrgService's updateOrgProfile method
        Organization updatedOrganization = organizationService.updateOrganizationProfile(id, request);
        //return new orgResponse using updatedUser and get methods from orgResponse
        return toOrganizationResponse(updatedOrganization);
    }

    //deactivating org
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrganization(@PathVariable Long id){
        //protect org deletion
        membershipService.requireOrganizationAdmin(
                getCurrentUserId(),
                id
        );
        //use orgService's deactivateOrg method
        organizationService.deleteOrganization(id);
    }

    private Long getCurrentUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Long) authentication.getPrincipal();
    }

    //convert Organization entity into OrganizationResponse DTO
    //using it to avoid repeating the same DTO conversion code in every endpoint
    //takes an org entity and creates an orgResponse
    private OrganizationResponse toOrganizationResponse(
            Organization organization) {

        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getDescription(),
                organization.getEmail(),
                organization.getPhone(),
                organization.getLogoUrl(),
                organization.getWebsiteUrl(),
                organization.getAddressLine1(),
                organization.getAddressLine2(),
                organization.getCity(),
                organization.getState(),
                organization.getPostalCode(),
                organization.getCountry(),
                organization.getCreatedAt(),
                organization.getUpdatedAt()
        );
    }
}
