package com.minelsaygisever.weatherqueryservicewebflux.model.dto.external;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WeatherApiResponse(
        Current current
) {
    public record Current(
            @JsonProperty("temp_c")
            Double tempC
    ) {}
}
