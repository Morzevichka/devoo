package ru.morzevichka.devoo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.morzevichka.devoo.dto.internal.ProjectServerCount;
import ru.morzevichka.devoo.model.Server;

import java.util.*;

public interface ServerRepository extends JpaRepository<Server, UUID> {
    Page<Server> findAllByProject_Id(UUID projectId, Pageable pageable);

    Set<Server> findAllByProject_Id(UUID projectId);

    Optional<Server> findByIdAndProject_Id(UUID id, UUID projectId);

    @Query("select s.project.id as projectId, count(s) as serverCount " +
            "from Server s " +
            "where s.project.id in :projectIds " +
            "group by s.project.id")
    Set<ProjectServerCount> countByProjects(@Param("projectIds")Collection<UUID> projectIds);
}
