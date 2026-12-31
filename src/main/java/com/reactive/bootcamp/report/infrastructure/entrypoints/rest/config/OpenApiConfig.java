package com.reactive.bootcamp.report.infrastructure.entrypoints.rest.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Report API",
        version = "1.0.0",
        description = "Manages the bootcamp reports used to get metrics"))
public class OpenApiConfig {
}