package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.CapacityResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.PersonResponse;

import java.time.LocalDate;
import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.CapacityResponseBuilder.aCapacityResponse;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.PersonResponseBuilder.aPersonResponse;

public class BootcampReportResponseBuilder {

    private Long bootcampId = 1L;
    private String name = "Backend Java";
    private String description = "Reactive Java bootcamp";
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 60;
    private Integer capacityQuantity = 1;
    private Integer technologyQuantity = 1;
    private Integer peopleQuantity = 1;
    private List<CapacityResponse> capacities = List.of(aCapacityResponse().build());
    private List<PersonResponse> people = List.of(aPersonResponse().build());

    public static BootcampReportResponseBuilder aBootcampReportResponse() {
        return new BootcampReportResponseBuilder();
    }

    public BootcampReportResponseBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampReportResponseBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public BootcampReportResponseBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public BootcampReportResponseBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampReportResponseBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public BootcampReportResponseBuilder withCapacityQuantity(Integer capacityQuantity) {
        this.capacityQuantity = capacityQuantity;
        return this;
    }

    public BootcampReportResponseBuilder withTechnologyQuantity(Integer technologyQuantity) {
        this.technologyQuantity = technologyQuantity;
        return this;
    }

    public BootcampReportResponseBuilder withPeopleQuantity(Integer peopleQuantity) {
        this.peopleQuantity = peopleQuantity;
        return this;
    }

    public BootcampReportResponseBuilder withCapacities(List<CapacityResponse> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampReportResponseBuilder withPeople(List<PersonResponse> people) {
        this.people = people;
        return this;
    }

    public BootcampReportResponse build() {
        return new BootcampReportResponse(
                bootcampId, name, description, launchDate, durationDays,
                capacityQuantity, technologyQuantity, peopleQuantity, capacities, people);
    }
}