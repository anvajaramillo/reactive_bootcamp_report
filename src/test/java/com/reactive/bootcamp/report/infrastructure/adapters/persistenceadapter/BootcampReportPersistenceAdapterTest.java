package com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampPeopleEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportDetailEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.BootcampReportEntity;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampPeopleEntityMapper;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampReportDetailEntityMapper;
import com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.mapper.BootcampReportEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import software.amazon.awssdk.core.async.SdkPublisher;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncIndex;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.model.Page;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryEnhancedRequest;
import software.amazon.awssdk.enhanced.dynamodb.model.UpdateItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportBuilder.aBootcampReport;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportDetailBuilder.aBootcampReportDetail;
import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.BootcampPeopleEntityBuilder.aBootcampPeopleEntity;
import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.BootcampReportDetailEntityBuilder.aBootcampReportDetailEntity;
import static com.reactive.bootcamp.report.infrastructure.adapters.persistenceadapter.entity.builder.BootcampReportEntityBuilder.aBootcampReportEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportPersistenceAdapterTest {

    private static final String HAS_MORE_PEOPLE =
            "attribute_not_exists(people_quantity) OR people_quantity < :newQuantity";
    private static final Map<String, AttributeValue> NEW_QUANTITY = Map.of(":newQuantity", AttributeValue.fromN("1"));
    private static final BootcampReport BOOTCAMP_REPORT = aBootcampReport().build();
    private static final BootcampReportEntity REPORT_ENTITY = aBootcampReportEntity().build();
    private static final BootcampPeople BOOTCAMP_PEOPLE = aBootcampPeople().build();
    private static final BootcampPeopleEntity PEOPLE_ENTITY = aBootcampPeopleEntity().build();
    private static final QueryEnhancedRequest MOST_POPULAR_QUERY = QueryEnhancedRequest.builder()
            .queryConditional(QueryConditional.keyEqualTo(key -> key.partitionValue("BOOTCAMP")))
            .scanIndexForward(false)
            .limit(1)
            .build();
    private static final BootcampReportDetail REPORT_DETAIL = aBootcampReportDetail().build();
    private static final BootcampReportDetail REPORT_DETAIL_WITHOUT_PEOPLE = aBootcampReportDetail()
            .withPeople(List.of())
            .build();
    private static final BootcampReportDetailEntity REPORT_DETAIL_ENTITY = aBootcampReportDetailEntity().build();
    private static final BootcampReportDetailEntity REPORT_DETAIL_ENTITY_WITHOUT_PEOPLE = aBootcampReportDetailEntity()
            .withPeople(null)
            .build();
    private static final IllegalStateException DATABASE_ERROR = new IllegalStateException("Connection refused");
    private static final ConditionalCheckFailedException OLDER_PEOPLE_LIST =
            ConditionalCheckFailedException.builder().message("The conditional request failed").build();

    @Mock
    private DynamoDbAsyncTable<BootcampReportEntity> bootcampReportTable;

    @Mock
    private DynamoDbAsyncTable<BootcampPeopleEntity> bootcampPeopleTable;

    @Mock
    private DynamoDbAsyncIndex<BootcampReportDetailEntity> peopleQuantityIndex;

    @Spy
    private BootcampReportEntityMapper bootcampReportEntityMapper = Mappers.getMapper(BootcampReportEntityMapper.class);

    @Spy
    private BootcampPeopleEntityMapper bootcampPeopleEntityMapper = Mappers.getMapper(BootcampPeopleEntityMapper.class);

    @Spy
    private BootcampReportDetailEntityMapper bootcampReportDetailEntityMapper =
            Mappers.getMapper(BootcampReportDetailEntityMapper.class);

    @Captor
    private ArgumentCaptor<BootcampReportEntity> reportCaptor;

    @Captor
    private ArgumentCaptor<UpdateItemEnhancedRequest<BootcampPeopleEntity>> peopleCaptor;

    private BootcampReportPersistenceAdapter bootcampReportPersistenceAdapter;

    @BeforeEach
    void setUp() {
        bootcampReportPersistenceAdapter = new BootcampReportPersistenceAdapter(
                bootcampReportTable, bootcampPeopleTable, peopleQuantityIndex, bootcampReportEntityMapper,
                bootcampPeopleEntityMapper, bootcampReportDetailEntityMapper);
    }

    @Test
    void shouldSaveReportWithTypeAndZeroPeople() {
        mockReportUpdate(CompletableFuture.completedFuture(REPORT_ENTITY));

        StepVerifier.create(bootcampReportPersistenceAdapter.save(BOOTCAMP_REPORT))
                .verifyComplete();

        assertThat(reportCaptor.getValue()).usingRecursiveComparison().isEqualTo(REPORT_ENTITY);
    }

    @Test
    void shouldReturnTechnicalErrorWhenReportCannotBeSaved() {
        mockReportUpdate(CompletableFuture.failedFuture(DATABASE_ERROR));

        verifyTechnicalError(bootcampReportPersistenceAdapter.save(BOOTCAMP_REPORT));
    }

    @Test
    void shouldUpdatePeopleOnlyIfThereAreMoreThanTheSavedOnes() {
        mockPeopleUpdate(CompletableFuture.completedFuture(PEOPLE_ENTITY));

        StepVerifier.create(bootcampReportPersistenceAdapter.updatePeople(BOOTCAMP_PEOPLE))
                .verifyComplete();

        UpdateItemEnhancedRequest<BootcampPeopleEntity> request = peopleCaptor.getValue();
        assertThat(request.item()).usingRecursiveComparison().isEqualTo(PEOPLE_ENTITY);
        assertEquals(HAS_MORE_PEOPLE, request.conditionExpression().expression());
        assertEquals(NEW_QUANTITY, request.conditionExpression().expressionValues());
    }

    @Test
    void shouldCompleteWithoutErrorWhenPeopleListIsOlderThanTheSavedOne() {
        mockPeopleUpdate(CompletableFuture.failedFuture(OLDER_PEOPLE_LIST));

        StepVerifier.create(bootcampReportPersistenceAdapter.updatePeople(BOOTCAMP_PEOPLE))
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalErrorWhenPeopleCannotBeUpdated() {
        mockPeopleUpdate(CompletableFuture.failedFuture(DATABASE_ERROR));

        verifyTechnicalError(bootcampReportPersistenceAdapter.updatePeople(BOOTCAMP_PEOPLE));
    }

    @Test
    void shouldReturnMostPopularBootcamp() {
        mockMostPopularQuery(Mono.just(Page.create(List.of(REPORT_DETAIL_ENTITY))));

        verifyMostPopularBootcamp(REPORT_DETAIL);
    }

    @Test
    void shouldReturnEmptyPeopleWhenNobodyHasEnrolledYet() {
        mockMostPopularQuery(Mono.just(Page.create(List.of(REPORT_DETAIL_ENTITY_WITHOUT_PEOPLE))));

        verifyMostPopularBootcamp(REPORT_DETAIL_WITHOUT_PEOPLE);
    }

    @Test
    void shouldReturnEmptyWhenThereAreNoReports() {
        mockMostPopularQuery(Mono.just(Page.create(List.of())));

        StepVerifier.create(bootcampReportPersistenceAdapter.findMostPopularBootcamp())
                .verifyComplete();
    }

    @Test
    void shouldReturnTechnicalErrorWhenMostPopularBootcampCannotBeFound() {
        mockMostPopularQuery(Mono.error(DATABASE_ERROR));

        verifyTechnicalError(bootcampReportPersistenceAdapter.findMostPopularBootcamp());
    }

    private void mockReportUpdate(CompletableFuture<BootcampReportEntity> result) {
        when(bootcampReportTable.updateItem(reportCaptor.capture())).thenReturn(result);
    }

    private void mockPeopleUpdate(CompletableFuture<BootcampPeopleEntity> result) {
        when(bootcampPeopleTable.updateItem(peopleCaptor.capture())).thenReturn(result);
    }

    private void mockMostPopularQuery(Mono<Page<BootcampReportDetailEntity>> result) {
        when(peopleQuantityIndex.query(MOST_POPULAR_QUERY)).thenReturn(SdkPublisher.adapt(result));
    }

    private void verifyMostPopularBootcamp(BootcampReportDetail expected) {
        StepVerifier.create(bootcampReportPersistenceAdapter.findMostPopularBootcamp())
                .expectNext(expected)
                .verifyComplete();
    }

    private void verifyTechnicalError(Mono<?> result) {
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    TechnicalException exception = assertInstanceOf(TechnicalException.class, error);
                    assertEquals(TechnicalMessage.INTERNAL_ERROR, exception.getTechnicalMessage());
                    assertSame(DATABASE_ERROR, exception.getCause());
                })
                .verify();
    }
}