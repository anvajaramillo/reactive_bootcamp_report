package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampPeopleEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.PersonEntity;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntityBuilder.aPersonEntity;

public class BootcampPeopleEntityBuilder {

    private Long id = 1L;
    private Integer peopleQuantity = 1;
    private List<PersonEntity> people = List.of(aPersonEntity().build());

    public static BootcampPeopleEntityBuilder aBootcampPeopleEntity() {
        return new BootcampPeopleEntityBuilder();
    }

    public BootcampPeopleEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public BootcampPeopleEntityBuilder withPeopleQuantity(Integer peopleQuantity) {
        this.peopleQuantity = peopleQuantity;
        return this;
    }

    public BootcampPeopleEntityBuilder withPeople(List<PersonEntity> people) {
        this.people = people;
        return this;
    }

    public BootcampPeopleEntity build() {
        return new BootcampPeopleEntity(id, peopleQuantity, people);
    }
}