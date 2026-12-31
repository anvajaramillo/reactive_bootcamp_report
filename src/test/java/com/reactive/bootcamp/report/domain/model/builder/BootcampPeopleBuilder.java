package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.Person;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.PersonBuilder.aPerson;

public class BootcampPeopleBuilder {

    private Long bootcampId = 1L;
    private List<Person> people = List.of(aPerson().build());

    public static BootcampPeopleBuilder aBootcampPeople() {
        return new BootcampPeopleBuilder();
    }

    public BootcampPeopleBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampPeopleBuilder withPeople(List<Person> people) {
        this.people = people;
        return this;
    }

    public BootcampPeople build() {
        return new BootcampPeople(bootcampId, people);
    }
}