package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BootcampReportMapper {

    @Mapping(target = "capacityQuantity", ignore = true)
    @Mapping(target = "technologyQuantity", ignore = true)
    BootcampReport toModel(BootcampReportRequest request);

    List<BootcampPeople> toBootcampPeople(List<BootcampPeopleRequest> requests);

    @Mapping(target = ".", source = "bootcampReport")
    @Mapping(target = "peopleQuantity", expression = "java(bootcampReportDetail.peopleQuantity())")
    BootcampReportResponse toResponse(BootcampReportDetail bootcampReportDetail);
}