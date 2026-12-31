package com.reactive.bootcamp.report.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TechnicalMessage {

    OK(200, "Operation completed successfully"),
    CREATED(201, "Resource created successfully"),
    NO_CONTENT(204, "Operation completed successfully"),
    INVALID_PARAMETERS(400, "Bad Parameters, please verify data"),
    NOT_FOUND(404, "Resource not found"),
    INTERNAL_ERROR(500, "Something went wrong, please try again");

    private final int code;
    private final String message;
}