package com.reactive.bootcamp.report.domain.spi;

import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import reactor.core.publisher.Mono;

public interface BootcampReportPersistencePort {
    Mono<Void> save(BootcampReport bootcampReport);
    Mono<Void> updatePeople(BootcampPeople bootcampPeople);
}