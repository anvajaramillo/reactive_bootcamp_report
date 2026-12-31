package com.reactive.bootcamp.report.domain.api;

import com.reactive.bootcamp.report.domain.model.BootcampPeople;
import com.reactive.bootcamp.report.domain.model.BootcampReport;
import com.reactive.bootcamp.report.domain.model.BootcampReportDetail;
import reactor.core.publisher.Mono;

import java.util.List;

public interface BootcampReportServicePort {
    Mono<Void> registerReport(BootcampReport bootcampReport);
    Mono<Void> updatePeople(List<BootcampPeople> bootcampPeople);
    Mono<BootcampReportDetail> getMostPopularBootcamp();
}