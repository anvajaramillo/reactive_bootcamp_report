package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util.builder;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util.ErrorDTO;

public class ErrorDTOBuilder {

    private int code = 400;
    private String param = "name";
    private String message = "Bootcamp name is required";

    public static ErrorDTOBuilder anErrorDTO() {
        return new ErrorDTOBuilder();
    }

    public ErrorDTOBuilder withCode(int code) {
        this.code = code;
        return this;
    }

    public ErrorDTOBuilder withParam(String param) {
        this.param = param;
        return this;
    }

    public ErrorDTOBuilder withMessage(String message) {
        this.message = message;
        return this;
    }

    public ErrorDTO build() {
        return new ErrorDTO(code, param, message);
    }
}