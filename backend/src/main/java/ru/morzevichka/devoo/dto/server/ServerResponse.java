package ru.morzevichka.devoo.dto.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.devoo.model.Server;
import ru.morzevichka.devoo.model.ServerCredentialType;
import ru.morzevichka.devoo.model.ServerStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record ServerResponse(
        UUID id,
        String name,
        @JsonProperty("project_id") UUID projectId,
        @JsonProperty("refresh_at")LocalDateTime refreshAt,
        @JsonProperty("components_count") Integer componentsCount,
        ServerStatus status,
        @JsonProperty("ssh_user") String sshUser,
        @JsonProperty("ssh_host") String sshHost,
        @JsonProperty("ssh_port") Integer sshPort,
        @JsonProperty("ssh_credential_type") ServerCredentialType sshCredentialType
) {

    public static ServerResponse fromEntity(Server entity) {
        return ServerResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .projectId(entity.getProject().getId())
                .refreshAt(entity.getRefreshAt())
                .componentsCount(0)
                .status(entity.getStatus())
                .sshUser(entity.getSshUser())
                .sshHost(entity.getSshHost())
                .sshPort(entity.getSshPort())
                .sshCredentialType(entity.getSshCredentialType())
                .build();
    }
}
