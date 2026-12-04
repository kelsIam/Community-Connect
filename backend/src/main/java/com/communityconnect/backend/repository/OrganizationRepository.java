package com.communityconnect.backend.repository;

import com.communityconnect.backend.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    //built-in methods are enough:
        //save() creates or updates an organization
        //findById() retrieves an organization
        //findAll() retrieves all organizations
        //deleteById() deletes an organization

    //custom queries for when we implement organization management

    //Spring Data JPA automatically implements existsByEmail() based on the method name
    //just like with UserRepository
    boolean existsByEmail(String email);
}
