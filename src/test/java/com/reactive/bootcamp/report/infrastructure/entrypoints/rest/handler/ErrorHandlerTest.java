package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.BusinessException;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebInputException;
import reactor.test.StepVerifier;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampReportRequestBuilder.aBootcampReportRequest;

class ErrorHandlerTest {

    private static final String MESSAGE_ID = "test-001";
    private static final BootcampReportRequest INVALID_REQUEST = aBootcampReportRequest().withName("").build();

    @Test
    void shouldReturnBadRequestWhenConstraintsAreViolated() {
        ConstraintViolationException error = new ConstraintViolationException(
                Validation.buildDefaultValidatorFactory().getValidator().validate(INVALID_REQUEST));

        assertStatus(error, HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnStatusOfTheMessageWhenABusinessRuleFails() {
        BusinessException error = new BusinessException(
                TechnicalMessage.INVALID_PARAMETERS, "Capacities are required", "capacities");

        assertStatus(error, HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnBadRequestWhenRequestCannotBeRead() {
        ServerWebInputException error = new ServerWebInputException("Failed to read HTTP message");

        assertStatus(error, HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturnInternalErrorWhenErrorIsUnexpected() {
        IllegalStateException error = new IllegalStateException("Connection refused");

        assertStatus(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private void assertStatus(Throwable error, HttpStatus expectedStatus) {
        StepVerifier.create(ErrorHandler.handle(error, MESSAGE_ID))
                .expectNextMatches(response -> response.statusCode().equals(expectedStatus))
                .verifyComplete();
    }
}