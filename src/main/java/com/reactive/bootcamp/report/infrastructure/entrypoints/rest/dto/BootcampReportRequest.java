package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public record BootcampReportRequest(

        @NotNull(message = "Bootcamp id is required")
        Long bootcampId,

        @NotBlank(message = "Bootcamp name is required")
        String name,

        @NotBlank(message = "Bootcamp description is required")
        String description,

        @NotNull(message = "Launch date is required")
        LocalDate launchDate,

        @NotNull(message = "Duration in days is required")
        @Positive(message = "Duration in days must be greater than 0")
        Integer durationDays,

        @NotEmpty(message = "Capacities are required")
        List<@NotNull(message = "Capacity must not be null") @Valid CapacityRequest> capacities) {
}