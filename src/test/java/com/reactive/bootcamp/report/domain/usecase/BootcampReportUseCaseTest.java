package com.reactive.bootcamp.report.domain.usecase;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.BusinessException;
import com.reactive.bootcamp.report.domain.exceptions.TechnicalException;
import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.domain.model.Capacity;
import com.reactive.bootcamp.report.domain.model.Technology;
import com.reactive.bootcamp.report.domain.spi.BootcampReportPersistencePort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.builder.BootcampPeopleBuilder.aBootcampPeople;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportBuilder.aBootcampReport;
import static com.reactive.bootcamp.report.domain.model.builder.BootcampReportDetailBuilder.aBootcampReportDetail;
import static com.reactive.bootcamp.report.domain.model.builder.CapacityBuilder.aCapacity;
import static com.reactive.bootcamp.report.domain.model.builder.TechnologyBuilder.aTechnology;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootcampReportUseCaseTest {

    private static final Technology JAVA = aTechnology().build();
    private static final Technology GIT = aTechnology().withId(2L).withName("Git").build();
    private static final Technology ANGULAR = aTechnology().withId(3L).withName("Angular").build();
    private static final List<Capacity> CAPACITIES_SHARING_GIT = List.of(
            aCapacity().withTechnologies(List.of(JAVA, GIT)).build(),
            aCapacity().withId(2L).withName("Frontend").withTechnologies(List.of(GIT, ANGULAR)).build());
    private static final BootcampReport NEW_REPORT = aBootcampReport()
            .withCapacities(CAPACITIES_SHARING_GIT)
            .withCapacityQuantity(null)
            .withTechnologyQuantity(null)
            .build();
    private static final BootcampReport REPORT_WITH_QUANTITIES = aBootcampReport()
            .withCapacities(CAPACITIES_SHARING_GIT)
            .withCapacityQuantity(2)
            .withTechnologyQuantity(3)
            .build();
    private static final BootcampPeople BOOTCAMP_PEOPLE = aBootcampPeople().build();
    private static final BootcampPeople OTHER_BOOTCAMP_PEOPLE = aBootcampPeople().withBootcampId(2L).build();
    private static final List<BootcampPeople> PEOPLE_OF_TWO_BOOTCAMPS =
            List.of(BOOTCAMP_PEOPLE, OTHER_BOOTCAMP_PEOPLE);
    private static final BootcampReportDetail MOST_POPULAR_BOOTCAMP = aBootcampReportDetail().build();
    private static final BootcampReportDetail BOOTCAMP_WITHOUT_PEOPLE = aBootcampReportDetail()
            .withPeople(List.of())
            .build();
    private static final TechnicalException TECHNICAL_ERROR = new TechnicalException(
            new IllegalStateException("Connection refused"), TechnicalMessage.INTERNAL_ERROR);

    @Mock
    private BootcampReportPersistencePort bootcampReportPersistencePort;

    @InjectMocks
    private BootcampReportUseCase bootcampReportUseCase;

    @Test
    void shouldSaveQuantitiesCountingEachTechnologyOnceWhenCapacitiesShareTechnologies() {
        when(bootcampReportPersistencePort.save(REPORT_WITH_QUANTITIES)).thenReturn(Mono.empty());

        StepVerifier.create(bootcampReportUseCase.registerReport(NEW_REPORT))
                .verifyComplete();

        verify(bootcampReportPersistencePort, times(1)).save(REPORT_WITH_QUANTITIES);
    }

    @Test
    void shouldReturnErrorWhenReportCannotBeSaved() {
        when(bootcampReportPersistencePort.save(REPORT_WITH_QUANTITIES)).thenReturn(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(bootcampReportUseCase.registerReport(NEW_REPORT))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();
    }

    @Test
    void shouldUpdatePeopleOfEveryBootcamp() {
        when(bootcampReportPersistencePort.updatePeople(BOOTCAMP_PEOPLE)).thenReturn(Mono.empty());
        when(bootcampReportPersistencePort.updatePeople(OTHER_BOOTCAMP_PEOPLE)).thenReturn(Mono.empty());

        StepVerifier.create(bootcampReportUseCase.updatePeople(PEOPLE_OF_TWO_BOOTCAMPS))
                .verifyComplete();

        verify(bootcampReportPersistencePort, times(1)).updatePeople(BOOTCAMP_PEOPLE);
        verify(bootcampReportPersistencePort, times(1)).updatePeople(OTHER_BOOTCAMP_PEOPLE);
    }

    @Test
    void shouldUpdateOtherBootcampsAndReturnErrorWhenOneUpdateFails() {
        when(bootcampReportPersistencePort.updatePeople(BOOTCAMP_PEOPLE)).thenReturn(Mono.error(TECHNICAL_ERROR));
        when(bootcampReportPersistencePort.updatePeople(OTHER_BOOTCAMP_PEOPLE)).thenReturn(Mono.empty());

        StepVerifier.create(bootcampReportUseCase.updatePeople(PEOPLE_OF_TWO_BOOTCAMPS))
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();

        verify(bootcampReportPersistencePort, times(1)).updatePeople(OTHER_BOOTCAMP_PEOPLE);
    }

    @Test
    void shouldReturnMostPopularBootcamp() {
        mockMostPopularBootcamp(Mono.just(MOST_POPULAR_BOOTCAMP));

        StepVerifier.create(bootcampReportUseCase.getMostPopularBootcamp())
                .expectNext(MOST_POPULAR_BOOTCAMP)
                .verifyComplete();
    }

    @Test
    void shouldReturnNotFoundWhenNoBootcampHasPeople() {
        mockMostPopularBootcamp(Mono.just(BOOTCAMP_WITHOUT_PEOPLE));

        verifyNotFound();
    }

    @Test
    void shouldReturnNotFoundWhenThereAreNoReports() {
        mockMostPopularBootcamp(Mono.empty());

        verifyNotFound();
    }

    @Test
    void shouldReturnErrorWhenMostPopularBootcampCannotBeFound() {
        mockMostPopularBootcamp(Mono.error(TECHNICAL_ERROR));

        StepVerifier.create(bootcampReportUseCase.getMostPopularBootcamp())
                .expectErrorMatches(error -> error == TECHNICAL_ERROR)
                .verify();
    }

    private void mockMostPopularBootcamp(Mono<BootcampReportDetail> result) {
        when(bootcampReportPersistencePort.findMostPopularBootcamp()).thenReturn(result);
    }

    private void verifyNotFound() {
        StepVerifier.create(bootcampReportUseCase.getMostPopularBootcamp())
                .expectErrorSatisfies(error -> {
                    BusinessException exception = assertInstanceOf(BusinessException.class, error);
                    assertEquals(TechnicalMessage.NOT_FOUND, exception.getTechnicalMessage());
                    assertEquals("There are no bootcamps with enrolled people", exception.getMessage());
                    assertEquals("people", exception.getParam());
                })
                .verify();
    }
}