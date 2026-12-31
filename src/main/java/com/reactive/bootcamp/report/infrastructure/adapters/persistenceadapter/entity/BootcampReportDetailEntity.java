package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.List;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
public class BootcampReportDetailEntity extends BootcampReportEntity {

    private List<PersonEntity> people;
}