package com.reactive.bootcamp.report.domain.usecase;

import com.reactive.bootcamp.report.domain.api.BootcampReportServicePort;
import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.domain.exceptions.BusinessException;
import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import com.reactive.bootcamp.report.domain.model.Capacity;
import com.reactive.bootcamp.report.domain.model.Technology;
import com.reactive.bootcamp.report.domain.spi.BootcampReportPersistencePort;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static com.reactive.bootcamp.report.domain.model.BootcampReport.aBootcampReport;

@RequiredArgsConstructor
public class BootcampReportUseCase implements BootcampReportServicePort {

    private static final int MAX_CONCURRENT_UPDATES = 5;
    private static final int UPDATE_PREFETCH = 1;
    private static final String NO_BOOTCAMPS_WITH_PEOPLE = "There are no bootcamps with enrolled people";
    private static final String PEOPLE_PARAM = "people";

    private final BootcampReportPersistencePort bootcampReportPersistencePort;

    @Override
    public Mono<Void> registerReport(BootcampReport bootcampReport) {
        return Mono.fromSupplier(() -> addQuantities(bootcampReport))
                .flatMap(bootcampReportPersistencePort::save);
    }

    @Override
    public Mono<Void> updatePeople(List<BootcampPeople> bootcampPeople) {
        return Flux.fromIterable(bootcampPeople)
                //allows updating to the others if one event fails
                .flatMapDelayError(
                        bootcampReportPersistencePort::updatePeople, MAX_CONCURRENT_UPDATES, UPDATE_PREFETCH)
                .then();
    }

    @Override
    public Mono<BootcampReportDetail> getMostPopularBootcamp() {
        return bootcampReportPersistencePort.findMostPopularBootcamp()
                .filter(BootcampReportDetail::hasPeople)
                .switchIfEmpty(Mono.error(() -> new BusinessException(
                        TechnicalMessage.NOT_FOUND, NO_BOOTCAMPS_WITH_PEOPLE, PEOPLE_PARAM)));
    }

    private BootcampReport addQuantities(BootcampReport bootcampReport) {
        List<Capacity> capacities = bootcampReport.capacities();

        return aBootcampReport(bootcampReport, capacities.size(), countTechnologies(capacities));
    }

    private int countTechnologies(List<Capacity> capacities) {
        return (int) capacities.stream()
                .flatMap(capacity -> capacity.technologies().stream())
                .map(Technology::id)
                .distinct()
                .count();
    }
}