package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.PersonRequest;

public class PersonRequestBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";

    public static PersonRequestBuilder aPersonRequest() {
        return new PersonRequestBuilder();
    }

    public PersonRequestBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonRequestBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonRequest build() {
        return new PersonRequest(id, name, email);
    }
}