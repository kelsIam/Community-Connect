package com.communityconnect.backend.service;

//handles creating, retrieving, updating, and deleting organizations

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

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

    //Create or update an organization
    public Organization updateOrganization(Organization organization){
        organization.setEmail(
                organization.getEmail().trim().toLowerCase(Locale.ROOT)
        );
        return organizationRepository.save(organization);
    }

    //Delete an organization
        //database currently prevents deleting an organization if it stil has memberships or invitations referencing it
        //useful safeguard - eventually add a deactivation workflow so orgs can be retired without deleting their history
    public void deleteOrganization(Long id){
        organizationRepository.deleteById(id);
    }
}
