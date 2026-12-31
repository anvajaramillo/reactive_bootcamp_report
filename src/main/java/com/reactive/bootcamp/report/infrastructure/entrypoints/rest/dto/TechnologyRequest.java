package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TechnologyRequest(

        @NotNull(message = "Technology id is required")
        Long id,

        @NotBlank(message = "Technology name is required")
        String name) {
}