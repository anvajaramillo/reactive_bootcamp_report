package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.PersonRequest;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.PersonRequestBuilder.aPersonRequest;

public class BootcampPeopleRequestBuilder {

    private Long bootcampId = 1L;
    private List<PersonRequest> people = List.of(aPersonRequest().build());

    public static BootcampPeopleRequestBuilder aBootcampPeopleRequest() {
        return new BootcampPeopleRequestBuilder();
    }

    public BootcampPeopleRequestBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampPeopleRequestBuilder withPeople(List<PersonRequest> people) {
        this.people = people;
        return this;
    }

    public BootcampPeopleRequest build() {
        return new BootcampPeopleRequest(bootcampId, people);
    }
}