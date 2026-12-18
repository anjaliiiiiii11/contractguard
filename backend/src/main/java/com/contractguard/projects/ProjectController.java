package com.contractguard.projects;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.contractguard.projects.ProjectDtos.*;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDto>> create(@AuthenticationPrincipal Jwt jwt,
                                                           @Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Project created",
                service.create(userId(jwt), request)));
    }
    @GetMapping
    public ApiResponse<List<ProjectDto>> list(@AuthenticationPrincipal Jwt jwt,
                                               @RequestParam(required = false) Long organizationId) {
        return ApiResponse.success("Projects loaded", service.list(userId(jwt), organizationId));
    }
    @GetMapping("/{projectId}")
    public ApiResponse<ProjectDto> get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long projectId) {
        return ApiResponse.success("Project loaded", service.get(userId(jwt), projectId));
    }
    @PutMapping("/{projectId}")
    public ApiResponse<ProjectDto> update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long projectId,
                                          @Valid @RequestBody UpdateProjectRequest request) {
        return ApiResponse.success("Project updated", service.update(userId(jwt), projectId, request));
    }
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long projectId) {
        service.delete(userId(jwt), projectId);
        return ResponseEntity.noContent().build();
    }
    private Long userId(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
}
