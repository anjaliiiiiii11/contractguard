package com.contractguard.organization;

import com.contractguard.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OrganizationAccessService {
    private final OrganizationMemberRepository members;
    public OrganizationAccessService(OrganizationMemberRepository members) { this.members = members; }

    public OrganizationMember requireMembership(Long organizationId, Long userId) {
        return members.findByOrganizationIdAndUserId(organizationId, userId)
                .orElseThrow(ApiException::forbidden);
    }

    public OrganizationMember requireRole(Long organizationId, Long userId, OrganizationRole... allowed) {
        OrganizationMember member = requireMembership(organizationId, userId);
        if (!Set.of(allowed).contains(member.getRole())) throw ApiException.forbidden();
        return member;
    }

    public void requireProjectManager(Long organizationId, Long userId) {
        requireRole(organizationId, userId, OrganizationRole.OWNER, OrganizationRole.ADMIN);
    }

    public ApiException ownerRequired() {
        return new ApiException(HttpStatus.FORBIDDEN, "OWNER_REQUIRED", "Only an organization owner can manage members");
    }
}
