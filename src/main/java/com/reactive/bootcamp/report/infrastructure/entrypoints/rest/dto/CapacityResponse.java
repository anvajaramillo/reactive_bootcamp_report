package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CapacityResponse(Long id, String name, List<TechnologyResponse> technologies) {
}