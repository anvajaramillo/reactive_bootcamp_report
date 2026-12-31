package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BootcampReportEntityMapper {

    @Mapping(target = "id", source = "bootcampId")
    @Mapping(target = "reportType", constant = BootcampReportEntity.REPORT_TYPE)
    @Mapping(target = "peopleQuantity", constant = "0")
    BootcampReportEntity toEntity(BootcampReport bootcampReport);
}