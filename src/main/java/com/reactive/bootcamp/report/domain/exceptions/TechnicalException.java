package com.reactive.bootcamp.report.domain.exceptions;

import com.reactive.bootcamp.report.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {

    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }
}