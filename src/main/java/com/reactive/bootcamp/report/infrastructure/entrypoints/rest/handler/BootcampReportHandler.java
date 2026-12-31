package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.handler;

import com.reactive.bootcamp.report.domain.api.BootcampReportServicePort;
import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.factory.ResponseFactory;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.helper.RequestHelper;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.mapper.BootcampReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BootcampReportHandler {

    private final BootcampReportServicePort bootcampReportServicePort;
    private final BootcampReportMapper bootcampReportMapper;
    private final RequestHelper requestHelper;

    public Mono<ServerResponse> registerReport(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBody(request, BootcampReportRequest.class)
                .map(bootcampReportMapper::toModel)
                .flatMap(bootcampReportServicePort::registerReport)
                .then(Mono.defer(() -> ResponseFactory.buildEmptyResponse(TechnicalMessage.CREATED, messageId)))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    public Mono<ServerResponse> updatePeople(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return requestHelper.getValidBodyList(request, BootcampPeopleRequest.class)
                .map(bootcampReportMapper::toBootcampPeople)
                .flatMap(bootcampReportServicePort::updatePeople)
                .then(Mono.defer(() -> ResponseFactory.buildEmptyResponse(TechnicalMessage.NO_CONTENT, messageId)))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }

    public Mono<ServerResponse> getMostPopularBootcamp(ServerRequest request) {
        String messageId = requestHelper.getMessageId(request);
        return bootcampReportServicePort.getMostPopularBootcamp()
                .map(bootcampReportMapper::toResponse)
                .flatMap(response -> ResponseFactory.buildSuccessResponse(TechnicalMessage.OK, messageId, response))
                .onErrorResume(ex -> ErrorHandler.handle(ex, messageId));
    }
}