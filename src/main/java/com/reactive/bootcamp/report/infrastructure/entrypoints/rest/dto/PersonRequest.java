package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PersonRequest(

        @NotNull(message = "Person id is required")
        Long id,

        @NotBlank(message = "Person name is required")
        String name,

        @NotBlank(message = "Person email is required")
        String email) {
}