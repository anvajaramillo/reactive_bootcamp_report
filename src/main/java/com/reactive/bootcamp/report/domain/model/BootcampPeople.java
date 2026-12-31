package com.reactive.bootcamp.report.domain.model;

import java.util.List;

public record BootcampPeople(Long bootcampId, List<Person> people) {

    public int peopleQuantity() {
        return people.size();
    }
}