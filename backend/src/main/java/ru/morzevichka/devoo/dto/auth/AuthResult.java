package ru.morzevichka.devoo.dto.auth;

import ru.morzevichka.devoo.dto.user.MeResponse;

public record AuthResult(
        String accessToken,
        String refreshToken,
        MeResponse user
) {}
