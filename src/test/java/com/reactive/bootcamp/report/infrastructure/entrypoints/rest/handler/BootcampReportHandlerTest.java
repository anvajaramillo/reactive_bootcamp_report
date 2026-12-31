package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.report.domain.api.BootcampReportServicePort;
import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.BusinessException;
import com.reactive.bootcamp.report.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.mapper.BootcampReportMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.reactive.function.server.EntityResponse;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportBuilder.aBootcampReport;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportDetailBuilder.aBootcampReportDetail;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampPeopleRequestBuilder.aBootcampPeopleRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampReportRequestBuilder.aBootcampReportRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampReportResponseBuilder.aBootcampReportResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportHandlerTest {

    private static final BootcampReportRequest REPORT_REQUEST = aBootcampReportRequest().build();
    private static final BootcampReportRequest INVALID_REPORT_REQUEST = aBootcampReportRequest().withName("").build();
    private static final BootcampReport NEW_REPORT = aBootcampReport()
            .withCapacityQuantity(null)
            .withTechnologyQuantity(null)
            .build();
    private static final BootcampPeopleRequest PEOPLE_REQUEST = aBootcampPeopleRequest().build();
    private static final BootcampPeopleRequest OTHER_PEOPLE_REQUEST = aBootcampPeopleRequest()
            .withBootcampId(2L)
            .build();
    private static final BootcampPeopleRequest INVALID_PEOPLE_REQUEST = aBootcampPeopleRequest()
            .withBootcampId(null)
            .build();
    private static final Flux<BootcampPeopleRequest> PEOPLE_REQUESTS = Flux.just(PEOPLE_REQUEST, OTHER_PEOPLE_REQUEST);
    private static final List<BootcampPeople> PEOPLE_OF_TWO_BOOTCAMPS = List.of(
            aBootcampPeople().build(),
            aBootcampPeople().withBootcampId(2L).build());
    private static final BootcampReportDetail MOST_POPULAR_BOOTCAMP = aBootcampReportDetail().build();
    private static final BootcampReportResponse MOST_POPULAR_RESPONSE = aBootcampReportResponse().build();
    private static final BusinessException NOT_FOUND_ERROR = new BusinessException(
            TechnicalMessage.NOT_FOUND, "There are no bootcamps with enrolled people", "people");
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

    @Mock
    private BootcampReportServicePort bootcampReportServicePort;

    @Spy
    private BootcampReportMapper bootcampReportMapper = Mappers.getMapper(BootcampReportMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private BootcampReportHandler bootcampReportHandler;

    @Test
    void shouldReturnCreatedWithoutBodyWhenReportIsRegistered() {
        when(bootcampReportServicePort.registerReport(NEW_REPORT)).thenReturn(Mono.empty());

        assertEmptyResponse(registerReport(Mono.just(REPORT_REQUEST)), HttpStatus.CREATED);

        verify(bootcampReportServicePort, times(1)).registerReport(NEW_REPORT);
    }

    @Test
    void shouldReturnBadRequestWhenReportFieldsAreInvalid() {
        assertStatus(registerReport(Mono.just(INVALID_REPORT_REQUEST)), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenReportBodyIsMissing() {
        assertStatus(registerReport(Mono.empty()), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenReportCannotBeRegistered() {
        when(bootcampReportServicePort.registerReport(NEW_REPORT)).thenReturn(Mono.error(TECHNICAL_ERROR));

        assertStatus(registerReport(Mono.just(REPORT_REQUEST)), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void shouldReturnNoContentWithoutBodyWhenPeopleAreUpdated() {
        when(bootcampReportServicePort.updatePeople(PEOPLE_OF_TWO_BOOTCAMPS)).thenReturn(Mono.empty());

        assertEmptyResponse(updatePeople(PEOPLE_REQUESTS), HttpStatus.NO_CONTENT);

        verify(bootcampReportServicePort, times(1)).updatePeople(PEOPLE_OF_TWO_BOOTCAMPS);
    }

    @Test
    void shouldReturnBadRequestWithoutUpdatingAnyBootcampWhenOneIsInvalid() {
        assertStatus(updatePeople(Flux.just(PEOPLE_REQUEST, INVALID_PEOPLE_REQUEST)), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @Test
    void shouldReturnBadRequestWhenPeopleBodyIsEmpty() {
        assertStatus(updatePeople(Flux.empty()), HttpStatus.BAD_REQUEST);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @Test
    void shouldReturnInternalErrorWhenPeopleCannotBeUpdated() {
        when(bootcampReportServicePort.updatePeople(PEOPLE_OF_TWO_BOOTCAMPS)).thenReturn(Mono.error(TECHNICAL_ERROR));

        assertStatus(updatePeople(PEOPLE_REQUESTS), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void shouldReturnMostPopularBootcamp() {
        when(bootcampReportServicePort.getMostPopularBootcamp()).thenReturn(Mono.just(MOST_POPULAR_BOOTCAMP));

        StepVerifier.create(getMostPopularBootcamp())
                .assertNext(response -> {
                    EntityResponse<?> entityResponse = assertInstanceOf(EntityResponse.class, response);
                    assertEquals(HttpStatus.OK, response.statusCode());
                    assertEquals(MOST_POPULAR_RESPONSE, entityResponse.entity());
                })
                .verifyComplete();

        verify(bootcampReportServicePort, times(1)).getMostPopularBootcamp();
    }

    @Test
    void shouldReturnNotFoundWhenNoBootcampHasPeople() {
        when(bootcampReportServicePort.getMostPopularBootcamp()).thenReturn(Mono.error(NOT_FOUND_ERROR));

        assertStatus(getMostPopularBootcamp(), HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldReturnInternalErrorWhenMostPopularBootcampCannotBeFound() {
        when(bootcampReportServicePort.getMostPopularBootcamp()).thenReturn(Mono.error(TECHNICAL_ERROR));

        assertStatus(getMostPopularBootcamp(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private Mono<ServerResponse> registerReport(Mono<BootcampReportRequest> body) {
        return bootcampReportHandler.registerReport(MockServerRequest.builder().body(body));
    }

    private Mono<ServerResponse> updatePeople(Flux<BootcampPeopleRequest> body) {
        return bootcampReportHandler.updatePeople(MockServerRequest.builder().body(body));
    }

    private Mono<ServerResponse> getMostPopularBootcamp() {
        return bootcampReportHandler.getMostPopularBootcamp(MockServerRequest.builder().build());
    }

    private void assertEmptyResponse(Mono<ServerResponse> result, HttpStatus expectedStatus) {
        StepVerifier.create(result)
                .assertNext(response -> {
                    assertEquals(expectedStatus, response.statusCode());
                    assertFalse(response instanceof EntityResponse);
                })
                .verifyComplete();
    }

    private void assertStatus(Mono<ServerResponse> result, HttpStatus expectedStatus) {
        StepVerifier.create(result)
                .expectNextMatches(response -> response.statusCode().equals(expectedStatus))
                .verifyComplete();
    }
}