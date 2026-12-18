package com.contractguard.organization;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class OrganizationDtos {
    private OrganizationDtos() { }
    public record CreateOrganizationRequest(@NotBlank @Size(max = 150) String name, @Size(max = 5000) String description) { }
    public record UpdateOrganizationRequest(@NotBlank @Size(max = 150) String name, @Size(max = 5000) String description) { }
    public record OrganizationDto(Long id, String name, String description, OrganizationRole role, Instant createdAt) { }
    public record MemberDto(Long userId, String fullName, String email, OrganizationRole role, Instant joinedAt) { }
    public record AddMemberRequest(@NotBlank @Email @Size(max = 255) String email, @NotNull OrganizationRole role) { }
}
