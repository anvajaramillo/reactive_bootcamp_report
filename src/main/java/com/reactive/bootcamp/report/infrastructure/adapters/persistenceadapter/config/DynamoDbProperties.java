package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("dynamodb")
public record DynamoDbProperties(String tableName, String region) {
}