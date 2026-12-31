package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.UpdateBehavior;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbUpdateBehavior;

import java.time.LocalDate;
import java.util.List;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BootcampReportEntity {

    public static final String REPORT_TYPE = "BOOTCAMP";
    public static final String PEOPLE_QUANTITY_INDEX = "people_quantity_index";

    @Getter(onMethod_ = {@DynamoDbPartitionKey, @DynamoDbAttribute("bootcamp_id")})
    private Long id;

    @Getter(onMethod_ = {
            @DynamoDbAttribute("report_type"),
            @DynamoDbSecondaryPartitionKey(indexNames = PEOPLE_QUANTITY_INDEX)})
    private String reportType;

    @Getter(onMethod_ = {
            @DynamoDbAttribute("people_quantity"),
            @DynamoDbSecondarySortKey(indexNames = PEOPLE_QUANTITY_INDEX),
            @DynamoDbUpdateBehavior(UpdateBehavior.WRITE_IF_NOT_EXISTS)})
    private Integer peopleQuantity;

    private String name;
    private String description;

    @Getter(onMethod_ = @DynamoDbAttribute("launch_date"))
    private LocalDate launchDate;

    @Getter(onMethod_ = @DynamoDbAttribute("duration_days"))
    private Integer durationDays;

    @Getter(onMethod_ = @DynamoDbAttribute("capacity_quantity"))
    private Integer capacityQuantity;

    @Getter(onMethod_ = @DynamoDbAttribute("technology_quantity"))
    private Integer technologyQuantity;

    private List<CapacityEntity> capacities;
}