package ru.morzevichka.devoo.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;

import java.util.UUID;

@Builder
public record MeResponse(
        UUID id,
        String email,
        String login,
        @JsonProperty("first_name")
        String firstName,
        @JsonProperty("last_name")
        String lastName,
        UserRole role
) {

    public static MeResponse fromEntity(User user) {
        return MeResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .login(user.getLogin())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }
}
