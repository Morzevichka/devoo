package ru.morzevichka.devoo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.morzevichka.devoo.dto.project.ProjectRequest;
import ru.morzevichka.devoo.exception.entity.EntityNotFoundException;
import ru.morzevichka.devoo.model.Project;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.repository.ProjectRepository;
import ru.morzevichka.devoo.service.ProjectService;
import ru.morzevichka.devoo.service.UserService;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;

    @Override
    public Page<Project> getPageable(UUID userId, Pageable pageable) {
        return projectRepository.findAllByUser_Id(userId, pageable);
    }

    @Override
    public Set<Project> getAll(UUID userId) {
        return projectRepository.findAllByUser_Id(userId);
    }

    @Override
    public Project getById(UUID id) {
        return projectRepository.findById(id)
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
    public Project update(UUID projectId, ProjectRequest body) {
        Project project = getById(projectId);

        project.setName(body.name());

        return projectRepository.save(project);
    }

    @Override
    public void delete(UUID projectId) {
        projectRepository.deleteById(projectId);
    }
}
