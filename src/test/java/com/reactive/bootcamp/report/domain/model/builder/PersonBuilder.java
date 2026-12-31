package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.Person;

public class PersonBuilder {

    private Long id = 1L;
    private String name = "Ana";
    private String email = "ana@mail.com";

    public static PersonBuilder aPerson() {
        return new PersonBuilder();
    }

    public PersonBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public PersonBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public PersonBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public Person build() {
        return new Person(id, name, email);
    }
}