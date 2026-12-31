package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.CapacityRequest;

import java.time.LocalDate;
import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.CapacityRequestBuilder.aCapacityRequest;

public class BootcampReportRequestBuilder {

    private Long bootcampId = 1L;
    private String name = "Backend Java";
    private String description = "Reactive Java bootcamp";
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 60;
    private List<CapacityRequest> capacities = List.of(aCapacityRequest().build());

    public static BootcampReportRequestBuilder aBootcampReportRequest() {
        return new BootcampReportRequestBuilder();
    }

    public BootcampReportRequestBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampReportRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public BootcampReportRequestBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public BootcampReportRequestBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampReportRequestBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public BootcampReportRequestBuilder withCapacities(List<CapacityRequest> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampReportRequest build() {
        return new BootcampReportRequest(bootcampId, name, description, launchDate, durationDays, capacities);
    }
}