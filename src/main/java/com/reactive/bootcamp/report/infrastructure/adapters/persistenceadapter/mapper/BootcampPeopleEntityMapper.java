package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampPeopleEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BootcampPeopleEntityMapper {

    @Mapping(target = "id", source = "bootcampId")
    @Mapping(target = "peopleQuantity", expression = "java(bootcampPeople.peopleQuantity())")
    BootcampPeopleEntity toEntity(BootcampPeople bootcampPeople);
}