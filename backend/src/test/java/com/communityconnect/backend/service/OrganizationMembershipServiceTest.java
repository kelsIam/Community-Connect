package com.communityconnect.backend.service;

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.entity.OrganizationMembership;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.OrganizationMembershipRepository;
import com.communityconnect.backend.repository.OrganizationRepository;
import com.communityconnect.backend.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrganizationMembershipServiceTest {
    @Mock
    private OrganizationMembershipRepository membershipRepository;

    @Mock
    private UserService userService;

    @Mock
    private OrganizationService organizationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private OrganizationMembershipService membershipService;

    @Mock
    private User user;

    @Mock
    private Organization organization;

    @Mock
    private OrganizationMembership membership;

    @Test
    void createMembershipRejectsDuplicateMembership() {
        when(userService.getUserById(1L)).thenReturn(user);
        when(organizationService.getOrganizationById(1L))
                .thenReturn(organization);
        when(membershipRepository.existsByUserAndOrganization(user, organization))
                .thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> membershipService.createMembership(
                        1L, 1L, "MEMBER", "ACTIVE"));

        verify(membershipRepository, never()).save(any());
    }

    @Test
    void createMembershipRejectsInvalidRole() {
        when(userService.getUserById(1L)).thenReturn(user);
        when(organizationService.getOrganizationById(1L))
                .thenReturn(organization);

        assertThrows(IllegalArgumentException.class,
                () -> membershipService.createMembership(
                        1L, 1L, "SUPERADMIN", "ACTIVE"));

        verify(membershipRepository, never()).save(any());
    }

    @Test
    void inactiveMembershipCannotAccessOrganization() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(organizationRepository.findById(1L))
                .thenReturn(Optional.of(organization));
        when(membershipRepository.findByUserAndOrganization(user, organization))
                .thenReturn(Optional.of(membership));
        when(membership.getStatus()).thenReturn("INACTIVE");

        assertThrows(ResponseStatusException.class,
                () -> membershipService.getActiveMembership(1L, 1L));
    }

    @Test
    void nonAdminCannotPerformAdminActions() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(organizationRepository.findById(1L))
                .thenReturn(Optional.of(organization));
        when(membershipRepository.findByUserAndOrganization(user, organization))
                .thenReturn(Optional.of(membership));
        when(membership.getStatus()).thenReturn("ACTIVE");
        when(membership.getRole()).thenReturn("MEMBER");

        assertThrows(ResponseStatusException.class,
                () -> membershipService.requireOrganizationAdmin(1L, 1L));
    }

    @Test
    void activeAdminCanPerformAdminActions() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(organizationRepository.findById(1L))
                .thenReturn(Optional.of(organization));
        when(membershipRepository.findByUserAndOrganization(user, organization))
                .thenReturn(Optional.of(membership));
        when(membership.getStatus()).thenReturn("ACTIVE");
        when(membership.getRole()).thenReturn("ADMIN");

        OrganizationMembership result =
                membershipService.requireOrganizationAdmin(1L, 1L);

        assertEquals(membership, result);
    }
}
