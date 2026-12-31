package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.Capacity;
import com.reactive.bootcamp.report.domain.model.Technology;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.TechnologyBuilder.aTechnology;

public class CapacityBuilder {

    private Long id = 1L;
    private String name = "Backend";
    private List<Technology> technologies = List.of(aTechnology().build());

    public static CapacityBuilder aCapacity() {
        return new CapacityBuilder();
    }

    public CapacityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public CapacityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CapacityBuilder withTechnologies(List<Technology> technologies) {
        this.technologies = technologies;
        return this;
    }

    public Capacity build() {
        return new Capacity(id, name, technologies);
    }
}