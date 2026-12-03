package ru.morzevichka.devoo.dto.server;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ru.morzevichka.devoo.model.ServerCredentialType;

public record ServerRequest(
        @NotBlank String name,

        @JsonProperty("ssh_host")
        @NotBlank String sshHost,

        @JsonProperty("ssh_user")
        @NotBlank String sshUser,

        @JsonProperty("ssh_port")
        @Min(1)
        @Max(65535)
        @NotNull Integer sshPort,

        @JsonProperty("ssh_credential_type")
        @NotNull ServerCredentialType sshCredentialType,

        @JsonProperty("ssh_secret")
        String sshSecret
) {
}
