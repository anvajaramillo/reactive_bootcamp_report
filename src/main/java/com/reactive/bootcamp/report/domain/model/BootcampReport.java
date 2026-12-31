package com.reactive.bootcamp.report.domain.model;

import java.time.LocalDate;
import java.util.List;

public record BootcampReport(Long bootcampId, String name, String description, LocalDate launchDate,
                             Integer durationDays, List<Capacity> capacities, Integer capacityQuantity,
                             Integer technologyQuantity) {

    public static BootcampReport aBootcampReport(BootcampReport bootcampReport, Integer capacityQuantity,
                                                 Integer technologyQuantity) {
        return new BootcampReport(
                bootcampReport.bootcampId(),
                bootcampReport.name(),
                bootcampReport.description(),
                bootcampReport.launchDate(),
                bootcampReport.durationDays(),
                bootcampReport.capacities(),
                capacityQuantity,
                technologyQuantity);
    }
}