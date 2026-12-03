package ru.morzevichka.devoo.dto.project;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record ProjectRequest(
        @NotBlank String name
) {
}
