package com.contractguard.organization;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class OrganizationAccessServiceTest {
    @Test
    void organizationMembershipIsRequired() {
        OrganizationMemberRepository members = mock(OrganizationMemberRepository.class);
        when(members.findByOrganizationIdAndUserId(51L, 12L)).thenReturn(Optional.empty());
        OrganizationAccessService access = new OrganizationAccessService(members);

        assertThatThrownBy(() -> access.requireMembership(51L, 12L))
                .hasMessage("You do not have access to this resource");
    }

    @Test
    void viewersCannotManageProjects() {
        Organization organization = new Organization("Example", null);
        OrganizationMember viewer = new OrganizationMember(organization, null, OrganizationRole.VIEWER);
        OrganizationMemberRepository members = mock(OrganizationMemberRepository.class);
        when(members.findByOrganizationIdAndUserId(51L, 12L)).thenReturn(Optional.of(viewer));
        OrganizationAccessService access = new OrganizationAccessService(members);

        assertThatThrownBy(() -> access.requireProjectManager(51L, 12L))
                .hasMessage("You do not have access to this resource");
    }
}
