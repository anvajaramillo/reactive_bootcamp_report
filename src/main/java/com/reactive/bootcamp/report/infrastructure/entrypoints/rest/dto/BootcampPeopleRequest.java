package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record BootcampPeopleRequest(

        @NotNull(message = "Bootcamp id is required")
        Long bootcampId,

        @NotEmpty(message = "People are required")
        List<@NotNull(message = "Person must not be null") @Valid PersonRequest> people) {
}