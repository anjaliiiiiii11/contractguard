package com.contractguard.organization;

import com.contractguard.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.contractguard.organization.OrganizationDtos.*;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
    private final OrganizationService service;
    public OrganizationController(OrganizationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<OrganizationDto>> create(@AuthenticationPrincipal Jwt jwt,
                                                                @Valid @RequestBody CreateOrganizationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Organization created",
                service.create(userId(jwt), request)));
    }

    @GetMapping
    public ApiResponse<List<OrganizationDto>> list(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.success("Organizations loaded", service.list(userId(jwt)));
    }

    @GetMapping("/{organizationId}")
    public ApiResponse<OrganizationDto> get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long organizationId) {
        return ApiResponse.success("Organization loaded", service.get(userId(jwt), organizationId));
    }

    @PutMapping("/{organizationId}")
    public ApiResponse<OrganizationDto> update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long organizationId,
                                               @Valid @RequestBody UpdateOrganizationRequest request) {
        return ApiResponse.success("Organization updated", service.update(userId(jwt), organizationId, request));
    }

    @GetMapping("/{organizationId}/members")
    public ApiResponse<List<MemberDto>> members(@AuthenticationPrincipal Jwt jwt, @PathVariable Long organizationId) {
        return ApiResponse.success("Organization members loaded", service.listMembers(userId(jwt), organizationId));
    }

    @PostMapping("/{organizationId}/members")
    public ResponseEntity<ApiResponse<MemberDto>> addMember(@AuthenticationPrincipal Jwt jwt,
            @PathVariable Long organizationId, @Valid @RequestBody AddMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Member added",
                service.addMember(userId(jwt), organizationId, request)));
    }

    @DeleteMapping("/{organizationId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@AuthenticationPrincipal Jwt jwt, @PathVariable Long organizationId,
                                             @PathVariable Long userId) {
        service.removeMember(userId(jwt), organizationId, userId);
        return ResponseEntity.noContent().build();
    }

    private Long userId(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
}
