package com.reactive.bootcamp.report.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.report.domain.model.builder.PersonBuilder.aPerson;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BootcampPeopleTest {

    private static final BootcampPeople BOOTCAMP_PEOPLE = aBootcampPeople()
            .withPeople(List.of(
                    aPerson().build(),
                    aPerson().withId(2L).withName("Luis").withEmail("luis@mail.com").build()))
            .build();

    @Test
    void shouldReturnPeopleQuantityWhenBootcampHasPeople() {
        assertEquals(2, BOOTCAMP_PEOPLE.peopleQuantity());
    }
}