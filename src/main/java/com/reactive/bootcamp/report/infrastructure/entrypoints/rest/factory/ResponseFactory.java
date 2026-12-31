package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.factory;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util.APIResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util.ErrorDTO;
import lombok.experimental.UtilityClass;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

import static com.reactive.bootcamp.report.infrastructure.entrypoints.rest.constant.EntryPointConstants.X_MESSAGE_ID;

@UtilityClass
public class ResponseFactory {

    public static <T> Mono<ServerResponse> buildSuccessResponse(TechnicalMessage message, String messageId, T data) {
        return ServerResponse.status(message.getCode())
                .header(X_MESSAGE_ID, messageId)
                .bodyValue(data);
    }

    public static Mono<ServerResponse> buildEmptyResponse(TechnicalMessage message, String messageId) {
        return ServerResponse.status(message.getCode())
                .header(X_MESSAGE_ID, messageId)
                .build();
    }

    public static Mono<ServerResponse> buildErrorResponse(TechnicalMessage error, String messageId,
                                                          List<ErrorDTO> errors) {
        return ServerResponse.status(error.getCode())
                .bodyValue(APIResponse.builder()
                        .message(error.getMessage())
                        .identifier(messageId)
                        .date(Instant.now().toString())
                        .errors(errors)
                        .build());
    }
}