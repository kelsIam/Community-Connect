package com.communityconnect.backend.repository;

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import javax.swing.text.html.Option;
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
    //EG tells Spring Data JPA to fetch the specified relationships as part of the query
        //Hibernate no longer needs to open a closed session to retrieve them as the records have already been loaded
    @EntityGraph(attributePaths = {"user", "organization"})
    List<OrganizationMembership> findByUser(User user);

    //get user and orgs when retrieving an org's members
    @EntityGraph(attributePaths = {"user", "organization"})
    List<OrganizationMembership> findByOrganization(Organization organization);

    //get all associations when retrieving a specific membership
    @Override
    @EntityGraph(attributePaths = {"user", "organization"})
    Optional<OrganizationMembership> findById(Long id);

    Optional<OrganizationMembership> findByUserAndOrganization(User user, Organization organization);

    boolean existsByUserAndOrganization(User user, Organization organization);
}
