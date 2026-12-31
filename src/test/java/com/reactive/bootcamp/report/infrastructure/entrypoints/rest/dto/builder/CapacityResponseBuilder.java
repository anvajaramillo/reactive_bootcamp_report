package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.CapacityResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.TechnologyResponse;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.TechnologyResponseBuilder.aTechnologyResponse;

public class CapacityResponseBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private List<TechnologyResponse> technologies = List.of(aTechnologyResponse().build());

    public static CapacityResponseBuilder aCapacityResponse() {
        return new CapacityResponseBuilder();
    }

    public CapacityResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityResponseBuilder withTechnologies(List<TechnologyResponse> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityResponse build() {
        return new CapacityResponse(id, name, technologies);
    }
}