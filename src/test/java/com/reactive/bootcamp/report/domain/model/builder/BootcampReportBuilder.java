package com.reactive.bootcamp.report.domain.model.builder;

import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.Capacity;

import java.time.LocalDate;
import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.CapacityBuilder.aCapacity;

public class BootcampReportBuilder {

    private Long bootcampId = 1L;
    private String name = "Backend Java";
    private String description = "Reactive Java bootcamp";
    private LocalDate launchDate = LocalDate.of(2027, 2, 1);
    private Integer durationDays = 60;
    private List<Capacity> capacities = List.of(aCapacity().build());
    private Integer capacityQuantity = 1;
    private Integer technologyQuantity = 1;

    public static BootcampReportBuilder aBootcampReport() {
        return new BootcampReportBuilder();
    }

    public BootcampReportBuilder withBootcampId(Long bootcampId) {
        this.bootcampId = bootcampId;
        return this;
    }

    public BootcampReportBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public BootcampReportBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public BootcampReportBuilder withLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
        return this;
    }

    public BootcampReportBuilder withDurationDays(Integer durationDays) {
        this.durationDays = durationDays;
        return this;
    }

    public BootcampReportBuilder withCapacities(List<Capacity> capacities) {
        this.capacities = capacities;
        return this;
    }

    public BootcampReportBuilder withCapacityQuantity(Integer capacityQuantity) {
        this.capacityQuantity = capacityQuantity;
        return this;
    }

    public BootcampReportBuilder withTechnologyQuantity(Integer technologyQuantity) {
        this.technologyQuantity = technologyQuantity;
        return this;
    }

    public BootcampReport build() {
        return new BootcampReport(
                bootcampId, name, description, launchDate, durationDays, capacities,
                capacityQuantity, technologyQuantity);
    }
}