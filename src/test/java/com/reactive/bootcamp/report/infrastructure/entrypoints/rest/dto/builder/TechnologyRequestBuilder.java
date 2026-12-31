package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.TechnologyRequest;

public class TechnologyRequestBuilder {

    private Long id = 1L;
    private String name = "Java";

    public static TechnologyRequestBuilder aTechnologyRequest() {
        return new TechnologyRequestBuilder();
    }

    public TechnologyRequestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyRequest build() {
        return new TechnologyRequest(id, name);
    }
}