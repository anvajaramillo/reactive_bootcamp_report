package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.TechnologyRequest;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;

public class CapacityRequestBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private List<TechnologyRequest> technologies = List.of(aTechnologyRequest().build());

    public static CapacityRequestBuilder aCapacityRequest() {
        return new CapacityRequestBuilder();
    }

    public CapacityRequestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityRequestBuilder withTechnologies(List<TechnologyRequest> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityRequest build() {
        return new CapacityRequest(id, name, technologies);
    }
}