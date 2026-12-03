package com.communityconnect.backend.repository;

import com.communityconnect.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    //JpaRepository gives us built-in database operations for the User entity, whose primary key is a Long
        //like:
        //save() creates or updates a user
        //findById() retrieves a user
        //findAll() retrieves all users
        //deleteById() deletes a user

    //both methods useful for registration and login
    //searches for a user using their email
        //Optional handles the possibility that no matching user exists
    Optional<User> findByEmail(String email);

    //checks whether an email is already registered
    boolean existsByEmail(String email);
}
