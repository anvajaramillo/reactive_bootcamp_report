package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import java.time.LocalDate;
import java.util.List;

public record BootcampReportResponse(
        Long bootcampId,
        String name,
        String description,
        LocalDate launchDate,
        Integer durationDays,
        Integer capacityQuantity,
        Integer technologyQuantity,
        Integer peopleQuantity,
        List<CapacityResponse> capacities,
        List<PersonResponse> people) {
}