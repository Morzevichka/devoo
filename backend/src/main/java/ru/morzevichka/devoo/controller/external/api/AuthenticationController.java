package ru.morzevichka.devoo.controller.external.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import ru.morzevichka.devoo.dto.auth.AuthResult;
import ru.morzevichka.devoo.dto.auth.LoginRequest;
import ru.morzevichka.devoo.dto.auth.RegisterRequest;
import ru.morzevichka.devoo.dto.user.MeResponse;
import ru.morzevichka.devoo.security.CookieManager;
import ru.morzevichka.devoo.service.AuthenticationService;

@Tag(name = "Auth")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final CookieManager cookieManager;

    @GetMapping("/csrf")
    public ResponseEntity<Void> csrf(CsrfToken csrfToken) {
        csrfToken.getToken();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<MeResponse> login(
            @Valid @RequestBody LoginRequest body,
            HttpServletResponse response
    ) {
        AuthResult authResult = authenticationService.login(body);
        cookieManager.addAuthCookie(response, authResult.accessToken(), authResult.refreshToken());
        return ResponseEntity.ok(authResult.user());
    }

    @PostMapping("/register")
    public ResponseEntity<MeResponse> register(
            @Valid @RequestBody RegisterRequest body,
            HttpServletResponse response
    ) {
        AuthResult authResult = authenticationService.register(body);
        cookieManager.addAuthCookie(response, authResult.accessToken(), authResult.refreshToken());
        return ResponseEntity.ok(authResult.user());
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(
            @CookieValue(name = CookieManager.REFRESH_TOKEN_KEY) String refreshToken,
            HttpServletResponse response
    ) {
        AuthResult authResult = authenticationService.refresh(refreshToken);
        cookieManager.addAuthCookie(response, authResult.accessToken(), authResult.refreshToken());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout")
    public void logout(HttpServletResponse response) {
        cookieManager.clearAuthCookie(response);
    }
}