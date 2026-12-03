package ru.morzevichka.devoo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.devoo.dto.project.ProjectRequest;
import ru.morzevichka.devoo.dto.project.ProjectResponse;
import ru.morzevichka.devoo.model.Project;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface ProjectService {

    Page<Project> getPageable(UUID userId, Pageable pageable);

    Set<Project> getAll(UUID userId);

    Project getById(UUID projectId, UUID userId);

    Project create(UUID userId, ProjectRequest body);

    Project update(UUID projectId, UUID userId, ProjectRequest body);

    void delete(UUID projectId, UUID userId);

    Project requireOwnedProject(UUID projectId, UUID userId);

    Collection<ProjectResponse> setServerCount(Collection<Project> projects);
}
