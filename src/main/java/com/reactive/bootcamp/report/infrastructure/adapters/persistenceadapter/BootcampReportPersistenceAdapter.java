package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.domain.spi.BootcampReportPersistencePort;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampPeopleEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportDetailEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampPeopleEntityMapper;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampReportDetailEntityMapper;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampReportEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

@Component
@RequiredArgsConstructor
public class BootcampReportPersistenceAdapter implements BootcampReportPersistencePort {

    private static final String NEW_QUANTITY = ":newQuantity";
    private static final String HAS_MORE_PEOPLE =
            "attribute_not_exists(people_quantity) OR people_quantity < " + NEW_QUANTITY;
    private static final QueryEnhancedRequest MOST_POPULAR_BOOTCAMP = QueryEnhancedRequest.builder()
            .queryConditional(QueryConditional.keyEqualTo(key -> key.partitionValue(BootcampReportEntity.REPORT_TYPE)))
            .scanIndexForward(false)
            .limit(1)
            .build();

    private final DynamoDbAsyncTable<BootcampReportEntity> bootcampReportTable;
    private final DynamoDbAsyncTable<BootcampPeopleEntity> bootcampPeopleTable;
    private final DynamoDbAsyncIndex<BootcampReportDetailEntity> peopleQuantityIndex;
    private final BootcampReportEntityMapper bootcampReportEntityMapper;
    private final BootcampPeopleEntityMapper bootcampPeopleEntityMapper;
    private final BootcampReportDetailEntityMapper bootcampReportDetailEntityMapper;

    @Override
    public Mono<Void> save(BootcampReport bootcampReport) {
        return Mono.fromSupplier(() -> bootcampReportEntityMapper.toEntity(bootcampReport))
                .flatMap(entity -> Mono.fromFuture(() -> bootcampReportTable.updateItem(entity)))
                .onErrorMap(error -> new TechnicalException(error, TechnicalMessage.INTERNAL_ERROR))
                .then();
    }

    @Override
    public Mono<Void> updatePeople(BootcampPeople bootcampPeople) {
        return Mono.fromSupplier(() -> bootcampPeopleEntityMapper.toEntity(bootcampPeople))
                .map(this::toUpdateRequest)
                .flatMap(request -> Mono.fromFuture(() -> bootcampPeopleTable.updateItem(request)))
                .onErrorComplete(ConditionalCheckFailedException.class)
                .onErrorMap(error -> new TechnicalException(error, TechnicalMessage.INTERNAL_ERROR))
                .then();
    }

    @Override
    public Mono<BootcampReportDetail> findMostPopularBootcamp() {
        return Mono.from(peopleQuantityIndex.query(MOST_POPULAR_BOOTCAMP))
                .flatMapIterable(Page::items)
                .next()
                .map(bootcampReportDetailEntityMapper::toModel)
                .onErrorMap(error -> new TechnicalException(error, TechnicalMessage.INTERNAL_ERROR));
    }

    private UpdateItemEnhancedRequest<BootcampPeopleEntity> toUpdateRequest(BootcampPeopleEntity entity) {
        Expression hasMorePeople = Expression.builder()
                .expression(HAS_MORE_PEOPLE)
                .putExpressionValue(NEW_QUANTITY, AttributeValue.fromN(entity.getPeopleQuantity().toString()))
                .build();

        return UpdateItemEnhancedRequest.builder(BootcampPeopleEntity.class)
                .item(entity)
                .conditionExpression(hasMorePeople)
                .build();
    }
}