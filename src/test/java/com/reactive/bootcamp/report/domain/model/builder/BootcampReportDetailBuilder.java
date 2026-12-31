package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.domain.model.Person;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportBuilder.aBootcampReport;
import static com.reactive.bootcamp.report.domain.model.builder.PersonBuilder.aPerson;

public class BootcampReportDetailBuilder {

    private BootcampReport bootcampReport = aBootcampReport().build();
    private List<Person> people = List.of(aPerson().build());

    public static BootcampReportDetailBuilder aBootcampReportDetail() {
        return new BootcampReportDetailBuilder();
    }

    public BootcampReportDetailBuilder withBootcampReport(BootcampReport bootcampReport) {
        this.bootcampReport = bootcampReport;
        return this;
    }

    public BootcampReportDetailBuilder withPeople(List<Person> people) {
        this.people = people;
        return this;
    }

    public BootcampReportDetail build() {
        return new BootcampReportDetail(bootcampReport, people);
    }
}