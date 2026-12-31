package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CapacityRequest(

        @NotNull(message = "Capacity id is required")
        Long id,

        @NotBlank(message = "Capacity name is required")
        String name,

        @NotNull(message = "Capacity technologies are required")
        List<@NotNull(message = "Technology must not be null") @Valid TechnologyRequest> technologies) {
}