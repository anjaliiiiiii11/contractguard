package com.contractguard.auth;

import com.contractguard.organization.OrganizationRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class AuthDtos {
    private AuthDtos() { }

    public record RegisterRequest(
            @NotBlank @Size(min = 2, max = 150) String fullName,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 12, max = 72) String password,
            @NotBlank @Size(min = 12, max = 72) String passwordConfirmation) { }

    public record LoginRequest(@NotBlank @Email @Size(max = 255) String email, @NotBlank String password) { }
    public record OrganizationMembershipDto(Long organizationId, String organizationName, OrganizationRole role) { }
    public record UserProfileDto(Long id, String fullName, String email, List<OrganizationMembershipDto> organizations) { }
    public record AuthSessionDto(String accessToken, long expiresIn, UserProfileDto user) { }
    public record UserCreatedDto(Long id, String fullName, String email, Instant createdAt) { }
}
