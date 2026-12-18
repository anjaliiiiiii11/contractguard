package com.contractguard.projects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ProjectDtos {
    private ProjectDtos() { }
    public record CreateProjectRequest(@NotNull Long organizationId, @NotBlank @Size(max = 150) String name,
                                       @Size(max = 5000) String description) { }
    public record UpdateProjectRequest(@NotBlank @Size(max = 150) String name,
                                       @Size(max = 5000) String description) { }
    public record ProjectDto(Long id, Long organizationId, String name, String description,
                             long version, Instant createdAt, Instant updatedAt) { }
}
