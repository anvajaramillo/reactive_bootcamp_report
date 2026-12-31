package com.reactive.bootcamp.report.domain.model;

import java.util.List;

public record BootcampReportDetail(BootcampReport bootcampReport, List<Person> people) {

    public int peopleQuantity() {
        return people.size();
    }

    public boolean hasPeople() {
        return !people.isEmpty();
    }
}