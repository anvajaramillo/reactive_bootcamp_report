package com.reactive.bootcamp.report.application.config;

import com.reactive.bootcamp.report.domain.api.BootcampReportServicePort;
import com.reactive.bootcamp.report.domain.spi.BootcampReportPersistencePort;
import com.reactive.bootcamp.report.domain.usecase.BootcampReportUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public BootcampReportServicePort bootcampReportServicePort(
            BootcampReportPersistencePort bootcampReportPersistencePort) {
        return new BootcampReportUseCase(bootcampReportPersistencePort);
    }
}