package com.contractguard.organization;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, Long> {
    @EntityGraph(attributePaths = {"organization", "user"})
    List<OrganizationMember> findByUserIdOrderByCreatedAt(Long userId);
    @EntityGraph(attributePaths = {"organization", "user"})
    List<OrganizationMember> findByOrganizationIdOrderByCreatedAt(Long organizationId);
    Optional<OrganizationMember> findByOrganizationIdAndUserId(Long organizationId, Long userId);
    boolean existsByOrganizationIdAndUserId(Long organizationId, Long userId);
    void deleteByOrganizationIdAndUserId(Long organizationId, Long userId);
}
