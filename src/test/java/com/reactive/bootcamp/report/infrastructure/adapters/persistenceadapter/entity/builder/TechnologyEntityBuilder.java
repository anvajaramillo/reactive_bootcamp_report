package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;

public class TechnologyEntityBuilder {

    private Long id = 1L;
    private String name = "Java";

    public static TechnologyEntityBuilder aTechnologyEntity() {
        return new TechnologyEntityBuilder();
    }

    public TechnologyEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public TechnologyEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TechnologyEntity build() {
        return new TechnologyEntity(id, name);
    }
}