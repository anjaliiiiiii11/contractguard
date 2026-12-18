package com.contractguard.projects;

import com.contractguard.common.exception.ApiException;
import com.contractguard.organization.Organization;
import com.contractguard.organization.OrganizationAccessService;
import com.contractguard.organization.OrganizationMemberRepository;
import com.contractguard.organization.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.contractguard.projects.ProjectDtos.*;

@Service
public class ProjectService {
    private final ProjectRepository projects;
    private final OrganizationRepository organizations;
    private final OrganizationMemberRepository members;
    private final OrganizationAccessService access;

    public ProjectService(ProjectRepository projects, OrganizationRepository organizations,
                          OrganizationMemberRepository members, OrganizationAccessService access) {
        this.projects = projects; this.organizations = organizations; this.members = members; this.access = access;
    }

    @Transactional
    public ProjectDto create(Long userId, CreateProjectRequest request) {
        access.requireProjectManager(request.organizationId(), userId);
        Organization organization = organizations.findById(request.organizationId())
                .orElseThrow(() -> ApiException.notFound("Organization"));
        Project project = projects.save(new Project(organization, request.name().trim(), clean(request.description())));
        return dto(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> list(Long userId, Long organizationId) {
        List<Project> result;
        if (organizationId != null) {
            access.requireMembership(organizationId, userId);
            result = projects.findByOrganizationIdOrderByCreatedAtDesc(organizationId);
        } else {
            List<Long> organizationIds = members.findByUserIdOrderByCreatedAt(userId).stream()
                    .map(m -> m.getOrganization().getId()).toList();
            result = organizationIds.isEmpty() ? List.of() : projects.findByOrganizationIdInOrderByCreatedAtDesc(organizationIds);
        }
        return result.stream().map(this::dto).toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto get(Long userId, Long projectId) { return dto(authorizedProject(userId, projectId)); }

    @Transactional
    public ProjectDto update(Long userId, Long projectId, UpdateProjectRequest request) {
        Project project = authorizedProject(userId, projectId);
        access.requireProjectManager(project.getOrganization().getId(), userId);
        project.update(request.name().trim(), clean(request.description()));
        return dto(project);
    }

    @Transactional
    public void delete(Long userId, Long projectId) {
        Project project = authorizedProject(userId, projectId);
        access.requireProjectManager(project.getOrganization().getId(), userId);
        projects.delete(project);
    }

    private Project authorizedProject(Long userId, Long projectId) {
        Project project = projects.findById(projectId).orElseThrow(() -> ApiException.notFound("Project"));
        access.requireMembership(project.getOrganization().getId(), userId);
        return project;
    }

    private ProjectDto dto(Project project) {
        return new ProjectDto(project.getId(), project.getOrganization().getId(), project.getName(),
                project.getDescription(), project.getVersion(), project.getCreatedAt(), project.getUpdatedAt());
    }
    private String clean(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
