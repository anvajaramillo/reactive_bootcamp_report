package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.CapacityEntity;

import java.time.LocalDate;
import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.CapacityEntityBuilder.aCapacityEntity;

public class BootcampReportEntityBuilder {

    private Long id = 1L;
    private String reportType = "BOOTCAMP";
    private Integer peopleQuantity = 0;
    private String name = "Backend Java";
    private String description = "Reactive Java bootcamp";
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 60;
    private Integer capacityQuantity = 1;
    private Integer technologyQuantity = 1;
    private List<CapacityEntity> capacities = List.of(aCapacityEntity().build());

    public static BootcampReportEntityBuilder aBootcampReportEntity() {
        return new BootcampReportEntityBuilder();
    }

    public BootcampReportEntityBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public BootcampReportEntityBuilder withReportType(String reportType) {
        this.reportType = reportType;
        return this;
    }

    public BootcampReportEntityBuilder withPeopleQuantity(Integer peopleQuantity) {
        this.peopleQuantity = peopleQuantity;
        return this;
    }

    public BootcampReportEntityBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public BootcampReportEntityBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public BootcampReportEntityBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampReportEntityBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public BootcampReportEntityBuilder withCapacityQuantity(Integer capacityQuantity) {
        this.capacityQuantity = capacityQuantity;
        return this;
    }

    public BootcampReportEntityBuilder withTechnologyQuantity(Integer technologyQuantity) {
        this.technologyQuantity = technologyQuantity;
        return this;
    }

    public BootcampReportEntityBuilder withCapacities(List<CapacityEntity> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampReportEntity build() {
        return new BootcampReportEntity(
                id, reportType, peopleQuantity, name, description, launchDate,
                durationDays, capacityQuantity, technologyQuantity, capacities);
    }
}