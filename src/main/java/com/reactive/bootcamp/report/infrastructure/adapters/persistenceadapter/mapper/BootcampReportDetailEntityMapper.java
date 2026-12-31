package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportDetailEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueMappingStrategy;

@Mapper(componentModel = "spring", nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT)
public interface BootcampReportDetailEntityMapper {

    @Mapping(target = "bootcampReport", source = "entity")
    BootcampReportDetail toModel(BootcampReportDetailEntity entity);

    @Mapping(target = "bootcampId", source = "id")
    BootcampReport toBootcampReport(BootcampReportDetailEntity entity);
}