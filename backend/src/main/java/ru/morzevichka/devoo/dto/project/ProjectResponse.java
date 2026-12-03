package ru.morzevichka.devoo.dto.project;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.devoo.model.Project;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ProjectResponse(
        UUID id,
        String name,
        Integer server_count,
        @JsonProperty("created_at")
        LocalDateTime createdAt
) {

    public static ProjectResponse fromEntity(Project project) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .createdAt(project.getCreatedAt())
                .build();
    }

    public static ProjectResponse fromEntity(Project project, Integer serverCount) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .server_count(serverCount)
                .createdAt(project.getCreatedAt())
                .build();
    }
}
