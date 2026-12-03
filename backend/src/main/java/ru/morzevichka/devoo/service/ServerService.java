package ru.morzevichka.devoo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.morzevichka.devoo.dto.server.ServerRequest;
import ru.morzevichka.devoo.model.Server;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface ServerService {

    Page<Server> getPageable(UUID userId, UUID projectId, Pageable pageable);

    Set<Server> getAll(UUID userId, UUID projectId);

    Server getById(UUID userId, UUID projectId, UUID serverId);

    Server create(UUID userId, UUID projectId, ServerRequest body);

    Server update(UUID userId, UUID projectId, UUID serverId, ServerRequest body);

    void delete(UUID userId, UUID projectId, UUID serverId);

    Server getServerWithPlainSshSecret(Server server);
}