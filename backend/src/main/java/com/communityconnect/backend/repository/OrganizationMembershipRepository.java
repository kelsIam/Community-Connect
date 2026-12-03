package com.communityconnect.backend.repository;

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationMembershipRepository extends JpaRepository<OrganizationMembership, Long> {
    //these methods:
        //Find all organizations a user belongs to.
        //Find all users belonging to an organization.
        //Check a specific user's membership in an organization.
        //Prevent duplicate memberships.

    //built-in methods:
        //save() creates or updates an organization
        //findById() retrieves an organization
        //findAll() retrieves all organizations
        //deleteById() deletes an organization

    // find all organizations a user belongs to
    List<OrganizationMembership> findByUser(User user);

    List<OrganizationMembership> findByOrganization(Organization organization);

    Optional<OrganizationMembership> findByUserAndOrganization(User user, Organization organization);

    boolean existsByUserAndOrganization(User user, Organization organization);
}
