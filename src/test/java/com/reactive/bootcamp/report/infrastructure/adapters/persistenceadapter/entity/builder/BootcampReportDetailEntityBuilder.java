package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportDetailEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.PersonEntity;

import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.BootcampReportEntityBuilder.aBootcampReportEntity;
import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntityBuilder.aPersonEntity;

public class BootcampReportDetailEntityBuilder {

    private BootcampReportEntity report = aBootcampReportEntity().withPeopleQuantity(1).build();
    private List<PersonEntity> people = List.of(aPersonEntity().build());

    public static BootcampReportDetailEntityBuilder aBootcampReportDetailEntity() {
        return new BootcampReportDetailEntityBuilder();
    }

    public BootcampReportDetailEntityBuilder withReport(BootcampReportEntity report) {
        this.report = report;
        return this;
    }

    public BootcampReportDetailEntityBuilder withPeople(List<PersonEntity> people) {
        this.people = people;
        return this;
    }

    public BootcampReportDetailEntity build() {
        BootcampReportDetailEntity entity = new BootcampReportDetailEntity();
        entity.setId(report.getId());
        entity.setReportType(report.getReportType());
        entity.setPeopleQuantity(report.getPeopleQuantity());
        entity.setName(report.getName());
        entity.setDescription(report.getDescription());
        entity.setLaunchDate(report.getLaunchDate());
        entity.setDurationDays(report.getDurationDays());
        entity.setCapacityQuantity(report.getCapacityQuantity());
        entity.setTechnologyQuantity(report.getTechnologyQuantity());
        entity.setCapacities(report.getCapacities());
        entity.setPeople(people);
        return entity;
    }
}