package ru.morzevichka.devoo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.morzevichka.devoo.dto.internal.ProjectServerCount;
import ru.morzevichka.devoo.dto.project.ProjectRequest;
import ru.morzevichka.devoo.dto.project.ProjectResponse;
import ru.morzevichka.devoo.exception.entity.EntityNotFoundException;
import ru.morzevichka.devoo.exception.permission.PermissionDeniedException;
import ru.morzevichka.devoo.model.Project;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.repository.ProjectRepository;
import ru.morzevichka.devoo.repository.ServerRepository;
import ru.morzevichka.devoo.service.ProjectService;
import ru.morzevichka.devoo.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ServerRepository serverRepository;

    @Override
    public Page<Project> getPageable(UUID userId, Pageable pageable) {
        return projectRepository.findAllByUser_Id(userId, pageable);
    }

    @Override
    public Set<Project> getAll(UUID userId) {
        return projectRepository.findAllByUser_Id(userId);
    }

    @Override
    public Project getById(UUID projectId, UUID userId) {
        return projectRepository.findByIdAndUser_Id(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException("project not found"));
    }

    @Override
    public Project create(UUID userId, ProjectRequest body) {
        if (userService.getById(userId) == null) {
            throw new EntityNotFoundException("user not found");
        }

        Project project = Project.builder()
                .name(body.name())
                .user(User.builder().id(userId).build())
                .build();

        return projectRepository.save(project);
    }

    @Override
    public Project update(UUID projectId, UUID userId, ProjectRequest body) {
        Project project = requireOwnedProject(projectId, userId);

        project.setName(body.name());

        return projectRepository.save(project);
    }

    @Override
    public void delete(UUID projectId, UUID userId) {
        Project project = requireOwnedProject(projectId, userId);
        projectRepository.delete(project);
    }

    @Override
    public Project requireOwnedProject(UUID projectId, UUID userId) {
        return projectRepository.findByIdAndUserId(projectId, userId)
                .orElseThrow(() -> new PermissionDeniedException("don't have access to this project"));
    }

    @Override
    public Collection<ProjectResponse> setServerCount(Collection<Project> projects) {
        if (projects.isEmpty()) {
            return List.of();
        }

        List<UUID> projectIds = projects.stream().map(Project::getId).toList();
        Map<UUID, Integer> counts = getProjectServerCount(projectIds);

        return projects.stream()
                .map(p -> ProjectResponse.fromEntity(p, counts.getOrDefault(p.getId(), 0)))
                .collect(Collectors.toSet());
    }

    private Map<UUID, Integer> getProjectServerCount(Collection<UUID> projectIds) {
        return serverRepository.countByProjects(projectIds)
                .stream()
                .collect(Collectors.toMap(ProjectServerCount::getProjectId, ProjectServerCount::getServerCount));
    }
}
