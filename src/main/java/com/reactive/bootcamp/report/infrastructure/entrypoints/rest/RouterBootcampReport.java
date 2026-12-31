package com.reactive.bootcamp.report.infrastructure.entrypoints.rest;

import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampPeopleRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportRequest;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.dto.BootcampReportResponse;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.handler.BootcampReportHandler;
import com.reactive.bootcamp.report.infrastructure.entrypoints.rest.util.APIResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterBootcampReport {

    private static final String BOOTCAMP_REPORTS_PATH = "/reports/bootcamps";
    private static final String MOST_POPULAR_BOOTCAMP_PATH = BOOTCAMP_REPORTS_PATH + "/most-popular";

    @Bean
    @RouterOperations({
            @RouterOperation(path = BOOTCAMP_REPORTS_PATH, method = RequestMethod.POST, operation = @Operation(
                    operationId = "registerReport",
                    summary = "Register the report of a bootcamp",
                    tags = "Bootcamp reports",
                    parameters = @Parameter(
                            in = ParameterIn.HEADER,
                            name = "x-message-id",
                            description = "Request identifier. Generated when it is not sent"),
                    requestBody = @RequestBody(
                            required = true,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = BootcampReportRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Report registered", content = @Content),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = BOOTCAMP_REPORTS_PATH, method = RequestMethod.PATCH, operation = @Operation(
                    operationId = "updatePeople",
                    summary = "Update the people enrolled in one or more bootcamps",
                    tags = "Bootcamp reports",
                    parameters = @Parameter(
                            in = ParameterIn.HEADER,
                            name = "x-message-id",
                            description = "Request identifier. Generated when it is not sent"),
                    requestBody = @RequestBody(
                            required = true,
                            content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    array = @ArraySchema(
                                            schema = @Schema(implementation = BootcampPeopleRequest.class)))),
                    responses = {
                            @ApiResponse(responseCode = "204", description = "People updated", content = @Content),
                            @ApiResponse(responseCode = "400", description = "Invalid request",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    })),
            @RouterOperation(path = MOST_POPULAR_BOOTCAMP_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "getMostPopularBootcamp",
                    summary = "Get the bootcamp with the most enrolled people",
                    tags = "Bootcamp reports",
                    parameters = @Parameter(
                            in = ParameterIn.HEADER,
                            name = "x-message-id",
                            description = "Request identifier. Generated when it is not sent"),
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Bootcamp with the most enrolled people",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = BootcampReportResponse.class))),
                            @ApiResponse(responseCode = "404",
                                    description = "There are no bootcamps with enrolled people",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Unexpected error",
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = APIResponse.class)))
                    }))
    })
    public RouterFunction<ServerResponse> bootcampReportRouterFunction(BootcampReportHandler bootcampReportHandler) {
        return route(POST(BOOTCAMP_REPORTS_PATH), bootcampReportHandler::registerReport)
                .andRoute(PATCH(BOOTCAMP_REPORTS_PATH), bootcampReportHandler::updatePeople)
                .andRoute(GET(MOST_POPULAR_BOOTCAMP_PATH), bootcampReportHandler::getMostPopularBootcamp);
    }
}