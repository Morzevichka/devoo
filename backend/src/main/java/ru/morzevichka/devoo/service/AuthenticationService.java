package ru.morzevichka.devoo.service;

import ru.morzevichka.devoo.dto.auth.AuthResult;
import ru.morzevichka.devoo.dto.auth.LoginRequest;
import ru.morzevichka.devoo.dto.auth.RegisterRequest;

public interface AuthenticationService {

    AuthResult login(LoginRequest body);

    AuthResult register(RegisterRequest body);

    AuthResult refresh(String token);
}
