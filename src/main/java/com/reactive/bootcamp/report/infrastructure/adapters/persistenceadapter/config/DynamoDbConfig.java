package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.config;

import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampPeopleEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportDetailEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbAsyncClient;

@Configuration
@EnableConfigurationProperties(DynamoDbProperties.class)
public class DynamoDbConfig {

    @Bean
    public DynamoDbAsyncClient dynamoDbAsyncClient(DynamoDbProperties properties) {
        return DynamoDbAsyncClient.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(DefaultCredentialsProvider.builder().build())
                .build();
    }

    @Bean
    public DynamoDbEnhancedAsyncClient dynamoDbEnhancedAsyncClient(DynamoDbAsyncClient dynamoDbAsyncClient) {
        return DynamoDbEnhancedAsyncClient.builder()
                .dynamoDbClient(dynamoDbAsyncClient)
                .build();
    }

    @Bean
    public DynamoDbAsyncTable<BootcampReportEntity> bootcampReportTable(DynamoDbEnhancedAsyncClient enhancedClient,
                                                                        DynamoDbProperties properties) {
        return enhancedClient.table(properties.tableName(), TableSchema.fromBean(BootcampReportEntity.class));
    }

    @Bean
    public DynamoDbAsyncTable<BootcampPeopleEntity> bootcampPeopleTable(DynamoDbEnhancedAsyncClient enhancedClient,
                                                                        DynamoDbProperties properties) {
        return enhancedClient.table(properties.tableName(), TableSchema.fromBean(BootcampPeopleEntity.class));
    }

    @Bean
    public DynamoDbAsyncIndex<BootcampReportDetailEntity> peopleQuantityIndex(
            DynamoDbEnhancedAsyncClient enhancedClient, DynamoDbProperties properties) {
        return enhancedClient.table(properties.tableName(), TableSchema.fromBean(BootcampReportDetailEntity.class))
                .index(BootcampReportEntity.PEOPLE_QUANTITY_INDEX);
    }
}