package ru.morzevichka.devoo.exception;

import lombok.Builder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

@Builder
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message
) {

    public static ErrorResponse create(Exception exception, HttpStatus status) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(exception.getMessage())
                .build();
    }

    public static ResponseEntity<ErrorResponse> buildResponse(Exception exception, HttpStatus status) {
        return ResponseEntity
                .status(status.value())
                .body(create(exception, status));
    }
}
