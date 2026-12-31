package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDTO(int code, String param, String message) {
}