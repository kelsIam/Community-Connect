package com.communityconnect.backend.service;

import com.communityconnect.backend.entity.Organization;
import com.communityconnect.backend.repository.OrganizationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrganizationServiceTest {
    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private OrganizationService organizationService;

    @Mock
    private Organization organization;

    @Test
    void saveOrganizationNormalizesNameAndEmail() {
        when(organization.getEmail()).thenReturn(" ORG@EXAMPLE.COM ");
        when(organization.getName()).thenReturn(" Test Organization ");
        when(organizationRepository.existsByEmail("org@example.com"))
                .thenReturn(false);
        when(organizationRepository.save(organization))
                .thenReturn(organization);

        Organization result =
                organizationService.saveOrganization(organization);

        verify(organization).setName("Test Organization");
        verify(organization).setEmail("org@example.com");
        verify(organizationRepository).save(organization);

        assertEquals(organization, result);
    }

    @Test
    void saveOrganizationRejectsDuplicateEmail() {
        when(organization.getEmail()).thenReturn("org@example.com");
        when(organizationRepository.existsByEmail("org@example.com"))
                .thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> organizationService.saveOrganization(organization));

        verify(organizationRepository, never()).save(any());
    }
}
