package ru.morzevichka.devoo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.devoo.model.Project;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    Set<Project> findAllByUser_Id(UUID userId);

    Page<Project> findAllByUser_Id(UUID userId, Pageable pageable);

    @Query("Select p from Project p " +
            "join fetch p.user " +
            "where p.id = :id and p.user.id = :userId")
    Optional<Project> findByIdAndUserId(@Param("id") UUID id, @Param("userId") UUID userId);

    Optional<Project> findByIdAndUser_Id(UUID id, UUID userId);
}
