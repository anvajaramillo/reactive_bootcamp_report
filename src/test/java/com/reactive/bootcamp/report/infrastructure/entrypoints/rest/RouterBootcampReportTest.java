package com.reactive.bootcamp.report.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.report.domain.api.BootcampReportServicePort;
import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.BusinessException;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.CapacityRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.TechnologyRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.handler.BootcampReportHandler;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.mapper.BootcampReportMapper;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportDetailBuilder.aBootcampReportDetail;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampPeopleRequestBuilder.aBootcampPeopleRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampReportRequestBuilder.aBootcampReportRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.BootcampReportResponseBuilder.aBootcampReportResponse;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.CapacityRequestBuilder.aCapacityRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.PersonRequestBuilder.aPersonRequest;
import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.builder.TechnologyRequestBuilder.aTechnologyRequest;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterBootcampReportTest {

    private static final String BOOTCAMP_REPORTS_PATH = "/reports/bootcamps";
    private static final String X_MESSAGE_ID = "x-message-id";
    private static final String BOOTCAMP_ID_REQUIRED = "Bootcamp id is required";
    private static final String BOOTCAMP_NAME_REQUIRED = "Bootcamp name is required";
    private static final String DESCRIPTION_REQUIRED = "Bootcamp description is required";
    private static final String LAUNCH_DATE_REQUIRED = "Launch date is required";
    private static final String DURATION_REQUIRED = "Duration in days is required";
    private static final String DURATION_POSITIVE = "Duration in days must be greater than 0";
    private static final String CAPACITIES_REQUIRED = "Capacities are required";
    private static final String CAPACITY_NAME_REQUIRED = "Capacity name is required";
    private static final String TECHNOLOGY_NAME_REQUIRED = "Technology name is required";
    private static final String PEOPLE_REQUIRED = "People are required";
    private static final String PERSON_NAME_REQUIRED = "Person name is required";
    private static final String PERSON_EMAIL_REQUIRED = "Person email is required";
    private static final BootcampPeopleRequest PEOPLE_REQUEST = aBootcampPeopleRequest().build();
    private static final BootcampPeopleRequest OTHER_PEOPLE_REQUEST = aBootcampPeopleRequest()
            .withBootcampId(2L)
            .build();
    private static final String MOST_POPULAR_BOOTCAMP_PATH = "/reports/bootcamps/most-popular";
    private static final String NO_BOOTCAMPS_WITH_PEOPLE = "There are no bootcamps with enrolled people";
    private static final String PEOPLE_PARAM = "people";
    private static final BootcampReportDetail MOST_POPULAR_BOOTCAMP = aBootcampReportDetail().build();
    private static final BootcampReportResponse MOST_POPULAR_RESPONSE = aBootcampReportResponse().build();
    private static final BusinessException NOT_FOUND_ERROR = new BusinessException(
            TechnicalMessage.NOT_FOUND, NO_BOOTCAMPS_WITH_PEOPLE, PEOPLE_PARAM);

    @Mock
    private BootcampReportServicePort bootcampReportServicePort;

    @Spy
    private BootcampReportMapper bootcampReportMapper = Mappers.getMapper(BootcampReportMapper.class);

    @Spy
    private RequestHelper requestHelper = new RequestHelper(
            Validation.buildDefaultValidatorFactory().getValidator());

    @InjectMocks
    private BootcampReportHandler bootcampReportHandler;

    @ParameterizedTest(name = "{0}")
    @MethodSource("validReports")
    void shouldReturnCreatedWithoutBodyWhenReportIsValid(String scenario, BootcampReportRequest request) {
        when(bootcampReportServicePort.registerReport(any(BootcampReport.class))).thenReturn(Mono.empty());

        send(HttpMethod.POST, request)
                .expectStatus().isCreated()
                .expectHeader().exists(X_MESSAGE_ID)
                .expectBody().isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidReports")
    void shouldReturnBadRequestWhenReportFieldIsInvalid(String scenario, BootcampReportRequest request,
                                                        String param, String message) {
        verifyFieldError(send(HttpMethod.POST, request), param, message);
    }

    @Test
    void shouldReturnAllErrorsWhenAllReportFieldsAreMissing() {
        send(HttpMethod.POST, Map.of())
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(6)
                .jsonPath("$.errors[?(@.param == 'bootcampId')].message").isEqualTo(BOOTCAMP_ID_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'name')].message").isEqualTo(BOOTCAMP_NAME_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'description')].message").isEqualTo(DESCRIPTION_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'launchDate')].message").isEqualTo(LAUNCH_DATE_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'durationDays')].message").isEqualTo(DURATION_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'capacities')].message").isEqualTo(CAPACITIES_REQUIRED);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unreadableReports")
    void shouldReturnBadRequestWhenReportFieldHasInvalidType(String scenario, Map<String, Object> body) {
        send(HttpMethod.POST, body)
                .expectStatus().isBadRequest();

        verifyNoInteractions(bootcampReportServicePort);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPeople")
    void shouldReturnNoContentWithoutBodyWhenPeopleAreValid(String scenario, List<BootcampPeopleRequest> request) {
        when(bootcampReportServicePort.updatePeople(anyList())).thenReturn(Mono.empty());

        send(HttpMethod.PATCH, request)
                .expectStatus().isNoContent()
                .expectHeader().exists(X_MESSAGE_ID)
                .expectBody().isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPeople")
    void shouldReturnBadRequestWhenPeopleFieldIsInvalid(String scenario, BootcampPeopleRequest request,
                                                        String param, String message) {
        verifyFieldError(send(HttpMethod.PATCH, List.of(PEOPLE_REQUEST, request)), param, message);
    }

    @Test
    void shouldReturnAllErrorsWhenAllPeopleFieldsAreMissing() {
        send(HttpMethod.PATCH, List.of(Map.of()))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(2)
                .jsonPath("$.errors[?(@.param == 'bootcampId')].message").isEqualTo(BOOTCAMP_ID_REQUIRED)
                .jsonPath("$.errors[?(@.param == 'people')].message").isEqualTo(PEOPLE_REQUIRED);

        verifyNoInteractions(bootcampReportServicePort);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("unreadablePeople")
    void shouldReturnBadRequestWhenPeopleBodyCannotBeUsed(String scenario, List<Map<String, Object>> body) {
        send(HttpMethod.PATCH, body)
                .expectStatus().isBadRequest();

        verifyNoInteractions(bootcampReportServicePort);
    }

    @Test
    void shouldReturnMostPopularBootcamp() {
        when(bootcampReportServicePort.getMostPopularBootcamp()).thenReturn(Mono.just(MOST_POPULAR_BOOTCAMP));

        getMostPopularBootcamp()
                .expectStatus().isOk()
                .expectHeader().exists(X_MESSAGE_ID)
                .expectBody(BootcampReportResponse.class).isEqualTo(MOST_POPULAR_RESPONSE);
    }

    @Test
    void shouldReturnNotFoundWhenNoBootcampHasPeople() {
        when(bootcampReportServicePort.getMostPopularBootcamp()).thenReturn(Mono.error(NOT_FOUND_ERROR));

        getMostPopularBootcamp()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(404)
                .jsonPath("$.errors[0].param").isEqualTo(PEOPLE_PARAM)
                .jsonPath("$.errors[0].message").isEqualTo(NO_BOOTCAMPS_WITH_PEOPLE);
    }

    private static Stream<Arguments> validReports() {
        return Stream.of(
                arguments("all fields are present", aBootcampReportRequest().build()),
                arguments("minimum duration", aBootcampReportRequest().withDurationDays(1).build()),
                arguments("capacity without technologies",
                        reportWithCapacity(aCapacityRequest().withTechnologies(List.of()).build())));
    }

    private static Stream<Arguments> invalidReports() {
        return Stream.of(
                arguments("null bootcamp id", aBootcampReportRequest().withBootcampId(null).build(),
                        "bootcampId", BOOTCAMP_ID_REQUIRED),
                arguments("null name", aBootcampReportRequest().withName(null).build(),
                        "name", BOOTCAMP_NAME_REQUIRED),
                arguments("empty name", aBootcampReportRequest().withName("").build(),
                        "name", BOOTCAMP_NAME_REQUIRED),
                arguments("blank name", aBootcampReportRequest().withName(" ").build(),
                        "name", BOOTCAMP_NAME_REQUIRED),
                arguments("null description", aBootcampReportRequest().withDescription(null).build(),
                        "description", DESCRIPTION_REQUIRED),
                arguments("empty description", aBootcampReportRequest().withDescription("").build(),
                        "description", DESCRIPTION_REQUIRED),
                arguments("blank description", aBootcampReportRequest().withDescription(" ").build(),
                        "description", DESCRIPTION_REQUIRED),
                arguments("null launch date", aBootcampReportRequest().withLaunchDate(null).build(),
                        "launchDate", LAUNCH_DATE_REQUIRED),
                arguments("null duration", aBootcampReportRequest().withDurationDays(null).build(),
                        "durationDays", DURATION_REQUIRED),
                arguments("zero duration", aBootcampReportRequest().withDurationDays(0).build(),
                        "durationDays", DURATION_POSITIVE),
                arguments("negative duration", aBootcampReportRequest().withDurationDays(-1).build(),
                        "durationDays", DURATION_POSITIVE),
                arguments("null capacities", aBootcampReportRequest().withCapacities(null).build(),
                        "capacities", CAPACITIES_REQUIRED),
                arguments("empty capacities", aBootcampReportRequest().withCapacities(List.of()).build(),
                        "capacities", CAPACITIES_REQUIRED),
                arguments("null capacity", reportWithCapacity(null),
                        "capacities[0].<list element>", "Capacity must not be null"),
                arguments("null capacity id", reportWithCapacity(aCapacityRequest().withId(null).build()),
                        "capacities[0].id", "Capacity id is required"),
                arguments("null capacity name", reportWithCapacity(aCapacityRequest().withName(null).build()),
                        "capacities[0].name", CAPACITY_NAME_REQUIRED),
                arguments("blank capacity name", reportWithCapacity(aCapacityRequest().withName(" ").build()),
                        "capacities[0].name", CAPACITY_NAME_REQUIRED),
                arguments("null technologies",
                        reportWithCapacity(aCapacityRequest().withTechnologies(null).build()),
                        "capacities[0].technologies", "Capacity technologies are required"),
                arguments("null technology", reportWithTechnology(null),
                        "capacities[0].technologies[0].<list element>", "Technology must not be null"),
                arguments("null technology id", reportWithTechnology(aTechnologyRequest().withId(null).build()),
                        "capacities[0].technologies[0].id", "Technology id is required"),
                arguments("null technology name", reportWithTechnology(aTechnologyRequest().withName(null).build()),
                        "capacities[0].technologies[0].name", TECHNOLOGY_NAME_REQUIRED),
                arguments("blank technology name", reportWithTechnology(aTechnologyRequest().withName(" ").build()),
                        "capacities[0].technologies[0].name", TECHNOLOGY_NAME_REQUIRED));
    }

    private static Stream<Arguments> unreadableReports() {
        return Stream.of(
                arguments("bootcamp id is not a number", Map.of("bootcampId", "abc")),
                arguments("launch date has invalid format", Map.of("launchDate", "01/02/2027")),
                arguments("duration is not a number", Map.of("durationDays", "abc")),
                arguments("capacities is not a list", Map.of("capacities", "abc")));
    }

    private static Stream<Arguments> validPeople() {
        return Stream.of(
                arguments("one bootcamp", List.of(PEOPLE_REQUEST)),
                arguments("two bootcamps", List.of(PEOPLE_REQUEST, OTHER_PEOPLE_REQUEST)));
    }

    private static Stream<Arguments> invalidPeople() {
        return Stream.of(
                arguments("null bootcamp id", aBootcampPeopleRequest().withBootcampId(null).build(),
                        "bootcampId", BOOTCAMP_ID_REQUIRED),
                arguments("null people", aBootcampPeopleRequest().withPeople(null).build(),
                        "people", PEOPLE_REQUIRED),
                arguments("empty people", aBootcampPeopleRequest().withPeople(List.of()).build(),
                        "people", PEOPLE_REQUIRED),
                arguments("null person", peopleWith(null),
                        "people[0].<list element>", "Person must not be null"),
                arguments("null person id", peopleWith(aPersonRequest().withId(null).build()),
                        "people[0].id", "Person id is required"),
                arguments("null person name", peopleWith(aPersonRequest().withName(null).build()),
                        "people[0].name", PERSON_NAME_REQUIRED),
                arguments("blank person name", peopleWith(aPersonRequest().withName(" ").build()),
                        "people[0].name", PERSON_NAME_REQUIRED),
                arguments("null person email", peopleWith(aPersonRequest().withEmail(null).build()),
                        "people[0].email", PERSON_EMAIL_REQUIRED),
                arguments("blank person email", peopleWith(aPersonRequest().withEmail(" ").build()),
                        "people[0].email", PERSON_EMAIL_REQUIRED));
    }

    private static Stream<Arguments> unreadablePeople() {
        return Stream.of(
                arguments("empty list", List.of()),
                arguments("bootcamp id is not a number", List.of(Map.of("bootcampId", "abc"))),
                arguments("people is not a list", List.of(Map.of("people", "abc"))));
    }

    private static BootcampReportRequest reportWithCapacity(CapacityRequest capacity) {
        return aBootcampReportRequest().withCapacities(Collections.singletonList(capacity)).build();
    }

    private static BootcampReportRequest reportWithTechnology(TechnologyRequest technology) {
        return reportWithCapacity(
                aCapacityRequest().withTechnologies(Collections.singletonList(technology)).build());
    }

    private static BootcampPeopleRequest peopleWith(PersonRequest person) {
        return aBootcampPeopleRequest().withPeople(Collections.singletonList(person)).build();
    }

    private void verifyFieldError(WebTestClient.ResponseSpec response, String param, String message) {
        response.expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.errors.length()").isEqualTo(1)
                .jsonPath("$.errors[0].code").isEqualTo(400)
                .jsonPath("$.errors[0].param").isEqualTo(param)
                .jsonPath("$.errors[0].message").isEqualTo(message);

        verifyNoInteractions(bootcampReportServicePort);
    }

    private WebTestClient.ResponseSpec send(HttpMethod method, Object body) {
        return webTestClient()
                .method(method)
                .uri(BOOTCAMP_REPORTS_PATH)
                .bodyValue(body)
                .exchange();
    }

    private WebTestClient.ResponseSpec getMostPopularBootcamp() {
        return webTestClient()
                .get()
                .uri(MOST_POPULAR_BOOTCAMP_PATH)
                .exchange();
    }

    private WebTestClient webTestClient() {
        return WebTestClient.bindToRouterFunction(
                        new RouterBootcampReport().bootcampReportRouterFunction(bootcampReportHandler))
                .build();
    }
}