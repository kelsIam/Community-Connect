package com.communityconnect.backend.service;

//handles creating, retrieving, updating, and deleting organizations

import com.communityconnect.backend.dto.UpdateOrgProfileRequest;
import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.repository.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class OrganizationService {
    //bring in OrganizationRepository
    private final OrganizationRepository organizationRepository;

    //constructor and initializer for OrganizationRepository
    public OrganizationService(OrganizationRepository organizationRepository){
        this.organizationRepository = organizationRepository;
    }

    //Retrieve all organizations
    public List<Organization> getAllOrganizations(){
        return organizationRepository.findAll();
    }

    //Retrieve an organization by ID
    public Organization getOrganizationById(Long id){
        return organizationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organization not found with ID: " + id
                ));
    }

    //Create an organization
    //handles creation and checks for duplicate emails
    public Organization saveOrganization(Organization organization){
        String normalizedEmail = organization.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if(organizationRepository.existsByEmail(normalizedEmail)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "An organization with this email already exists.");
        }
        organization.setName(organization.getName().trim());
        organization.setEmail(normalizedEmail);
        return organizationRepository.save(organization);
    }

    //Update an organization
    //retrieves the existing organization and updates its fields
        //we don't replace the entire entity during an update
        //we modify the existing entity, preserving its ID and creation timestamp
    public Organization updateOrganizationProfile(Long id, UpdateOrgProfileRequest request){
        Organization organization = getOrganizationById(id);
        String normalizedEmail = request.getEmail()
                .trim().toLowerCase(Locale.ROOT);

        if(!organization.getEmail().equals(normalizedEmail) && organizationRepository.existsByEmail(normalizedEmail)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An organization with this email already exists.");
        }

        organization.setName(request.getName().trim());
        organization.setDescription(request.getDescription());
        organization.setEmail(normalizedEmail);
        organization.setPhone(request.getPhone());
        organization.setWebsiteUrl(request.getWebsiteUrl());
        organization.setAddressLine1(request.getAddressLine1());
        organization.setAddressLine2(request.getAddressLine2());
        organization.setCity(request.getCity());
        organization.setState(request.getState());
        organization.setPostalCode(request.getPostalCode());
        organization.setCountry(request.getCountry());
        organization.setLogoUrl(request.getLogoUrl());

        return organizationRepository.save(organization);
    }

    //Delete an organization
        //database currently prevents deleting an organization if it stil has memberships or invitations referencing it
        //useful safeguard - eventually add a deactivation workflow so orgs can be retired without deleting their history
    public void deleteOrganization(Long id) {
        Organization organization = getOrganizationById(id);
        organizationRepository.delete(organization);
    }

    //why do we only create/save/update an org through setEmail?
    //the saveUser method receives an entire Org object, not just an email address
    //object contains name, email, password, phone, and photo URL
    //email setter is there to normalize email before saving it
    //then the save() method saves the entire object including all its populated fields

    //this method is valid: public void deleteOrganization(Long id){
    //        organizationRepository.deleteById(id);
    //    }
    //but there is an important consideration in our app:
        //an org can have org memberships referencing it and invitations referencing it
        //because these records have foreign keys pointing to the org,
        //PostgreSQL will prevent deletion while those references exist
    //this is what we want, we don't want to accidentally delete an org and leave orphaned records
    //the version being used retrieves the org first. advantage = we can return a clearer error if the org doesn't exist
}
