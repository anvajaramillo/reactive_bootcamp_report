package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.helper;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.reactive.function.server.MockServerRequest;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.UUID;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampPeopleRequestBuilder.aBootcampPeopleRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestHelperTest {

    private static final String MESSAGE_ID = "test-001";
    private static final BootcampPeopleRequest VALID_REQUEST = aBootcampPeopleRequest().build();
    private static final BootcampPeopleRequest INVALID_REQUEST = aBootcampPeopleRequest()
            .withBootcampId(null)
            .build();

    private final RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @Test
    void shouldReturnBodyWhenItIsValid() {
        StepVerifier.create(getValidBody(Mono.just(VALID_REQUEST)))
                .expectNext(VALID_REQUEST)
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenBodyIsInvalid() {
        StepVerifier.create(getValidBody(Mono.just(INVALID_REQUEST)))
                .expectError(ConstraintViolationException.class)
                .verify();
    }

    @Test
    void shouldReturnInputErrorWhenBodyIsMissing() {
        verifyBodyRequired(getValidBody(Mono.empty()));
    }

    @Test
    void shouldReturnBodyListWhenAllElementsAreValid() {
        StepVerifier.create(getValidBodyList(Flux.just(VALID_REQUEST, VALID_REQUEST)))
                .expectNext(List.of(VALID_REQUEST, VALID_REQUEST))
                .verifyComplete();
    }

    @Test
    void shouldReturnValidationErrorWhenOneElementOfTheListIsInvalid() {
        StepVerifier.create(getValidBodyList(Flux.just(VALID_REQUEST, INVALID_REQUEST)))
                .expectError(ConstraintViolationException.class)
                .verify();
    }

    @Test
    void shouldReturnInputErrorWhenBodyListIsEmpty() {
        verifyBodyRequired(getValidBodyList(Flux.empty()));
    }

    @Test
    void shouldAcceptValidBody() {
        assertDoesNotThrow(() -> requestHelper.validate(VALID_REQUEST));
    }

    @Test
    void shouldThrowExceptionWithViolationsWhenBodyIsInvalid() {
        ConstraintViolationException exception = assertThrows(
                ConstraintViolationException.class, () -> requestHelper.validate(INVALID_REQUEST));

        assertEquals(1, exception.getConstraintViolations().size());
        ConstraintViolation<?> violation = exception.getConstraintViolations().iterator().next();
        assertEquals("bootcampId", violation.getPropertyPath().toString());
        assertEquals("Bootcamp id is required", violation.getMessage());
    }

    @Test
    void shouldReturnMessageIdFromHeader() {
        MockServerRequest request = MockServerRequest.builder().header("x-message-id", MESSAGE_ID).build();

        assertEquals(MESSAGE_ID, requestHelper.getMessageId(request));
    }

    @Test
    void shouldGenerateMessageIdWhenHeaderIsMissing() {
        MockServerRequest request = MockServerRequest.builder().build();

        String messageId = requestHelper.getMessageId(request);

        assertDoesNotThrow(() -> UUID.fromString(messageId));
    }

    private Mono<BootcampPeopleRequest> getValidBody(Mono<BootcampPeopleRequest> body) {
        return requestHelper.getValidBody(MockServerRequest.builder().body(body), BootcampPeopleRequest.class);
    }

    private Mono<List<BootcampPeopleRequest>> getValidBodyList(Flux<BootcampPeopleRequest> body) {
        return requestHelper.getValidBodyList(MockServerRequest.builder().body(body), BootcampPeopleRequest.class);
    }

    private void verifyBodyRequired(Mono<?> result) {
        StepVerifier.create(result)
                .expectErrorSatisfies(error -> {
                    ServerWebInputException exception = assertInstanceOf(ServerWebInputException.class, error);
                    assertEquals("Request body is required", exception.getReason());
                })
                .verify();
    }
}