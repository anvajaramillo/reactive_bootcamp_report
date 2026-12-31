package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.PersonResponse;

public class PersonResponseBuilder {

    private String name = "Ana";
    private String email = "ana@mail.com";

    public static PersonResponseBuilder aPersonResponse() {
        return new PersonResponseBuilder();
    }

    public PersonResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonResponseBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public PersonResponse build() {
        return new PersonResponse(name, email);
    }
}