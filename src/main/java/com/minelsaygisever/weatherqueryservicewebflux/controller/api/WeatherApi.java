package com.minelsaygisever.weatherqueryservicewebflux.controller.api;

import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherRecentQueriesResponse;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequestMapping("/api/v1/weather")
@Validated
@Tag(name = "Weather API", description = "Operations related to weather queries")
public interface WeatherApi {

    @Operation(
            summary = "Get weather by location",
            description = "Fetches the current weather average for a given city name from multiple providers.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful operation",
                            content = @Content(schema = @Schema(implementation = WeatherResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid location parameter"
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal server error or provider failure"
                    )
            }
    )
    @GetMapping
    Mono<ResponseEntity<WeatherResponse>> getWeather(
            @Parameter(description = "City name (e.g. Istanbul)", required = true, example = "Istanbul")
            @RequestParam("q")
            @NotBlank(message = "Location parameter cannot be empty")
            String location
    );

    @Operation(
            summary = "Get recent query logs",
            description = "Retrieves audit logs of the latest weather queries made to the system.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successful operation",
                            content = @Content(
                                    mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = WeatherRecentQueriesResponse.class))
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "Internal server error"
                    )
            }
    )
    @GetMapping("/logs")
    Flux<WeatherRecentQueriesResponse> getRecentQueries(
            @Parameter(description = "Filter logs by city name")
            @RequestParam(value = "location", required = false) String location,

            @Parameter(description = "Max number of records to return (Default: 10)")
            @RequestParam(value = "limit", defaultValue = "10")
            @Min(value = 1, message = "Limit must be greater than 0") int limit

    );
}
