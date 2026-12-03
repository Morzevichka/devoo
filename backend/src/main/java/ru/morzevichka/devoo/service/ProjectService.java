package ru.morzevichka.devoo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.devoo.dto.project.ProjectRequest;
import ru.morzevichka.devoo.model.Project;

import java.util.Set;
import java.util.UUID;

public interface ProjectService {

    Page<Project> getPageable(UUID userId, Pageable pageable);

    Set<Project> getAll(UUID userId);

    Project getById(UUID id);

    Project create(UUID id, ProjectRequest body);

    Project update(UUID projectId, ProjectRequest body);

    void delete(UUID projectId);
}
