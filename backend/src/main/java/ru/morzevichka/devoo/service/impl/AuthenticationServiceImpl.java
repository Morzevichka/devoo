package ru.morzevichka.devoo.service.impl;

import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import ru.morzevichka.devoo.dto.auth.AuthResult;
import ru.morzevichka.devoo.dto.auth.LoginRequest;
import ru.morzevichka.devoo.dto.auth.RegisterRequest;
import ru.morzevichka.devoo.dto.user.MeResponse;
import ru.morzevichka.devoo.model.User;
import ru.morzevichka.devoo.model.UserRole;
import ru.morzevichka.devoo.security.CustomUserDetails;
import ru.morzevichka.devoo.security.jwt.JwtProvider;
import ru.morzevichka.devoo.service.AuthenticationService;
import ru.morzevichka.devoo.service.UserService;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;
    private final JwtProvider jwtProvider;
    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResult login(LoginRequest body) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        body.username(),
                        body.password()
                )
        );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        if (userDetails != null) {
            User user = userDetails.getUser();
            return createAuthResult(user);
        }
        return null;
    }

    @Override
    public AuthResult register(RegisterRequest body) {
        User user = userService.create(
                body.email(),
                body.login(),
                body.firstName(),
                body.lastName(),
                body.password(),
                UserRole.USER
        );

        return createAuthResult(user);
    }

    @Override
    public AuthResult refresh(String token) {
        if (token == null || token.isBlank()) {
            throw new BadCredentialsException("Missing refresh token");
        }

        try {
            jwtProvider.isRefreshTokenValid(token);
        } catch (JwtException ex) {
            throw new BadCredentialsException("Invalid Refresh Token");
        }

        String username;
        try {
            username = jwtProvider.extractUsername(token);
        } catch (JwtException ex) {
            throw new BadCredentialsException("Can't extract username from refresh token");
        }

        User user = userService.getByEmail(username);

        return createAuthResult(user);
    }

    private AuthResult createAuthResult(User user) {
        String accessToken = jwtProvider.generateToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user.getEmail());

        return new AuthResult(
                accessToken,
                refreshToken,
                MeResponse.fromEntity(user)
        );
    }
}
