package com.minelsaygisever.weatherqueryservicewebflux.model.dto.external;

public record WeatherStackResponse(
        Current current
) {
    public record Current(
            Double temperature
    ) {}
}