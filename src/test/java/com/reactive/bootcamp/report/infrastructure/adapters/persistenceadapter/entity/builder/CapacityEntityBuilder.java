package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.TechnologyEntityBuilder.aTechnologyEntity;

public class CapacityEntityBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private List<TechnologyEntity> technologies = List.of(aTechnologyEntity().build());

    public static CapacityEntityBuilder aCapacityEntity() {
        return new CapacityEntityBuilder();
    }

    public CapacityEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityEntityBuilder withTechnologies(List<TechnologyEntity> technologies) {
        this.technologies = technologies;
        return this;
    }

    public CapacityEntity build() {
        return new CapacityEntity(id, name, technologies);
    }
}