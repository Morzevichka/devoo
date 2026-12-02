package ru.morzevichka.devoo.controller.external.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.morzevichka.devoo.dto.user.MeResponse;
import ru.morzevichka.devoo.exception.user.UserNotFoundException;
import ru.morzevichka.devoo.service.UserService;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(@AuthenticationPrincipal UUID userId) {
        return ResponseEntity.ok(
                MeResponse.fromEntity(userService.getById(userId))
        );
    }
}
