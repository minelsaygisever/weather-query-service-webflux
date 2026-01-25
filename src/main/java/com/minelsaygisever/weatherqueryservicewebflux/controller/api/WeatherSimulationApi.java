package com.minelsaygisever.weatherqueryservicewebflux.controller.api;

import com.minelsaygisever.weatherqueryservicewebflux.model.dto.SimulationResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

@RequestMapping("/api/v1/simulation")
@Tag(name = "Simulation API", description = "Endpoints for testing batch request aggregation under load")
@Validated
public interface WeatherSimulationApi {

    @Operation(
            summary = "Trigger Batch Requests",
            description = "Sends concurrent requests to trigger the aggregator logic. Simulates high-traffic scenarios."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Simulation completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request count (max 100)"),
            @ApiResponse(responseCode = "500", description = "Internal server error during simulation")
    })
    @GetMapping("/batch")
    Mono<SimulationResult> triggerBatchRequest(
            @Parameter(description = "Target city for weather requests", example = "Istanbul")
            @RequestParam(defaultValue = "Istanbul") String city,

            @Parameter(description = "Concurrent requests (1-100)", example = "10")
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Count must be at least 1")
            @Max(value = 100, message = "Simulation limit is 100 requests")
            int count
    );
}
