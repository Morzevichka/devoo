package ru.morzevichka.devoo.controller.external.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.morzevichka.devoo.dto.ListResponse;
import ru.morzevichka.devoo.dto.PageResponse;
import ru.morzevichka.devoo.dto.project.ProjectRequest;
import ru.morzevichka.devoo.dto.project.ProjectResponse;
import ru.morzevichka.devoo.model.Project;
import ru.morzevichka.devoo.service.ProjectService;

import java.net.URI;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping("/all")
    public ResponseEntity<ListResponse<ProjectResponse>> getProjects(@AuthenticationPrincipal UUID userId) {
        Set<Project> projects = projectService.getAll(userId);
        Collection<ProjectResponse> projectResponses = projectService.setServerCount(projects);
        return ResponseEntity.ok(new ListResponse<>(projectResponses));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ProjectResponse>> getProjects(
            @AuthenticationPrincipal UUID userId,
            @PageableDefault(size=20) Pageable pageable
    ) {
        Page<Project> pageProjects = projectService.getPageable(userId, pageable);
        Collection<ProjectResponse> projectResponses = projectService.setServerCount(pageProjects.getContent());

        return ResponseEntity.ok(
                PageResponse.fromPage(
                        pageProjects,
                        projectResponses
                )
        );
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @AuthenticationPrincipal UUID userId,
            @RequestBody @Valid ProjectRequest body
    ) {
        Project project = projectService.create(userId, body);
        URI uri = URI.create("/api/projects/" + project.getId());
        return ResponseEntity
                .created(uri)
                .body(ProjectResponse.fromEntity(project));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(
            @AuthenticationPrincipal UUID userId,
            @PathVariable(name = "id") UUID projectId,
            @RequestBody @Valid ProjectRequest body
    ) {
        Project project = projectService.update(projectId, userId, body);

        return ResponseEntity.ok(ProjectResponse.fromEntity(project));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID id
    ) {
        projectService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }
}
