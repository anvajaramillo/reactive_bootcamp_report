package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.TechnologyResponse;

public class TechnologyResponseBuilder {

    private Long id = 1L;
    private String name = "Java";

    public static TechnologyResponseBuilder aTechnologyResponse() {
        return new TechnologyResponseBuilder();
    }

    public TechnologyResponseBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyResponse build() {
        return new TechnologyResponse(id, name);
    }
}