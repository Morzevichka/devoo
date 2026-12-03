package ru.morzevichka.devoo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.morzevichka.devoo.model.Project;

import java.util.Set;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    Set<Project> findAllByUser_Id(UUID userId);

    Page<Project> findAllByUser_Id(UUID userId, Pageable pageable);
}
