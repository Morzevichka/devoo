package ru.morzevichka.devoo.exception.permission;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.morzevichka.devoo.exception.ErrorResponse;

@RestControllerAdvice
public class PermissionExceptionHandler {

    @ExceptionHandler(PermissionDeniedException.class)
    public ResponseEntity<ErrorResponse> permissionDeniedHandler(PermissionDeniedException ex) {
        return ErrorResponse.buildResponse(ex, HttpStatus.FORBIDDEN);
    }
}
