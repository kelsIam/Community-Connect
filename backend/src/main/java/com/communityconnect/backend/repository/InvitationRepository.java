package com.communityconnect.backend.repository;

import com.communityconnect.backend.entity.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

//no @Repository because Spring Data automatically discovers repository interfaces extending JpaRepository so it's not required

public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    //look up an invitation using its code
    Optional<Invitation> findByCode(String Code);

    //check whether a code already exists before generating another one
    boolean existsByCode(String code);

    //handle whether an invitation is active or expired in the service layer
}
