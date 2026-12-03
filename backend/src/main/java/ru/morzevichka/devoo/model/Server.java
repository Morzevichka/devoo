package ru.morzevichka.devoo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "servers")
public class Server {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(name = "refresh_at")
    private LocalDateTime refreshAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ServerStatus status = ServerStatus.UNKNOWN;

    @Column(name = "ssh_host", nullable = false)
    private String sshHost;

    @Column(name = "ssh_user", nullable = false)
    private String sshUser;

    @Min(1)
    @Max(65535)
    @Column(name = "ssh_port", nullable = false)
    private Integer sshPort;

    @Enumerated(EnumType.STRING)
    @Column(name = "ssh_credential_type", nullable = false)
    private ServerCredentialType sshCredentialType;

    @Column(name = "ssh_secret", nullable = false)
    private byte[] sshSecret;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Transient
    private String plainSshSecret;
}
