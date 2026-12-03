package ru.morzevichka.devoo.controller.external.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.morzevichka.devoo.dto.ListResponse;
import ru.morzevichka.devoo.dto.PageResponse;
import ru.morzevichka.devoo.dto.server.ServerRequest;
import ru.morzevichka.devoo.dto.server.ServerResponse;
import ru.morzevichka.devoo.model.Server;
import ru.morzevichka.devoo.service.ServerService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/servers")
@RequiredArgsConstructor
public class ServerController {

    private final ServerService serverService;

    @GetMapping
    public ResponseEntity<PageResponse<ServerResponse>> getPageable(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UUID userId,
            @PageableDefault Pageable pageable
    ) {
        return ResponseEntity.ok(
                PageResponse.fromPage(serverService.getPageable(userId, projectId, pageable), ServerResponse::fromEntity)
        );
    }

    @GetMapping("/all")
    public ResponseEntity<ListResponse<ServerResponse>> getAll(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID projectId
    ) {
        return ResponseEntity.ok(ListResponse.fromEntityCollection(serverService.getAll(userId, projectId), ServerResponse::fromEntity));
    }

    @GetMapping("/{serverId}")
    public ResponseEntity<ServerResponse> getServer(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID projectId,
            @PathVariable UUID serverId
    ) {
        return ResponseEntity.ok(ServerResponse.fromEntity(serverService.getById(userId, projectId, serverId)));
    }

    @PostMapping
    public ResponseEntity<ServerResponse> createServer(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID projectId,
            @Valid @RequestBody ServerRequest body
    ) {
        Server server = serverService.create(userId, projectId, body);
        URI uri = URI.create(String.format("/api/projects/%s/servers/%s", projectId, server.getId()));

        return ResponseEntity.created(uri).body(ServerResponse.fromEntity(server));
    }

    @PutMapping("/{serverId}")
    public ResponseEntity<ServerResponse> updateServer(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID projectId,
            @PathVariable UUID serverId,
            @Valid @RequestBody ServerRequest body
    ) {
        return ResponseEntity.ok(ServerResponse.fromEntity(serverService.update(userId, projectId, serverId, body)));
    }

    @DeleteMapping("/{serverId}")
    public ResponseEntity<Void> deleteServer(
            @AuthenticationPrincipal UUID userId,
            @PathVariable UUID projectId,
            @PathVariable UUID serverId
    ) {
        serverService.delete(userId, projectId, serverId);
        return ResponseEntity.noContent().build();
    }
}
