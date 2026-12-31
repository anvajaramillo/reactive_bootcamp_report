package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.Technology;

public class TechnologyBuilder {

    private Long id = 1L;
    private String name = "Java";

    public static TechnologyBuilder aTechnology() {
        return new TechnologyBuilder();
    }

    public TechnologyBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public Technology build() {
        return new Technology(id, name);
    }
}