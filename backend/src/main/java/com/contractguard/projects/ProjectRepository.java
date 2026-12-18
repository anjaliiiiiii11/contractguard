package com.contractguard.projects;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByOrganizationIdInOrderByCreatedAtDesc(List<Long> organizationIds);
    List<Project> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
}
