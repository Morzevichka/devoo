package ru.morzevichka.devoo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.encrypt.AesGcmBytesEncryptor;
import org.springframework.stereotype.Service;
import ru.morzevichka.devoo.dto.server.ServerRequest;
import ru.morzevichka.devoo.exception.entity.EntityNotFoundException;
import ru.morzevichka.devoo.model.Project;
import ru.morzevichka.devoo.model.Server;
import ru.morzevichka.devoo.model.ServerStatus;
import ru.morzevichka.devoo.repository.ServerRepository;
import ru.morzevichka.devoo.service.ProjectService;
import ru.morzevichka.devoo.service.ServerService;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServerServiceImpl implements ServerService {

    private final ServerRepository serverRepository;
    private final ProjectService projectService;
    private final AesGcmBytesEncryptor sshEncryptor;

    @Override
    public Page<Server> getPageable(UUID userId, UUID projectId, Pageable pageable) {
        projectService.requireOwnedProject(projectId, userId);
        return serverRepository.findAllByProject_Id(projectId, pageable);
    }

    @Override
    public Set<Server> getAll(UUID userId, UUID projectId) {
        projectService.requireOwnedProject(projectId, userId);
        return serverRepository.findAllByProject_Id(projectId);
    }

    @Override
    public Server getById(UUID userId, UUID projectId, UUID serverId) {
        projectService.requireOwnedProject(projectId, userId);

        return serverRepository.findByIdAndProject_Id(serverId, projectId)
                        .orElseThrow(() -> new EntityNotFoundException("Server not found"));
    }

    @Override
    public Server create(UUID userId, UUID projectId, ServerRequest body) {
        Project project = projectService.requireOwnedProject(projectId, userId);


        Server server = Server.builder()
                .name(body.name())
                .status(ServerStatus.UNKNOWN)
                .sshHost(body.sshHost())
                .sshUser(body.sshUser())
                .sshPort(body.sshPort())
                .sshCredentialType(body.sshCredentialType())
                .sshSecret(sshEncryptor.encrypt(body.sshSecret().getBytes()))
                .project(project)
                .build();

        System.out.println("HELLO");

        return serverRepository.save(server);
    }

    @Override
    public Server update(UUID userId, UUID projectId, UUID serverId, ServerRequest body) {
        Server server = getById(userId, projectId, serverId);

        server.setName(body.name());
        server.setSshHost(body.sshHost());
        server.setSshPort(body.sshPort());
        server.setSshUser(body.sshUser());

        if (body.sshSecret() != null) {
            server.setSshCredentialType(body.sshCredentialType());
            server.setSshSecret(sshEncryptor.encrypt(body.sshSecret().getBytes()));
        }

        return serverRepository.save(server);
    }

    @Override
    public void delete(UUID userId, UUID projectId, UUID serverId) {
        serverRepository.delete(getById(userId, projectId, serverId));
    }

    @Override
    public Server getServerWithPlainSshSecret(Server server) {
        String plainSecret = new String(sshEncryptor.decrypt(server.getSshSecret()));
        server.setPlainSshSecret(plainSecret);
        return server;
    }

}
