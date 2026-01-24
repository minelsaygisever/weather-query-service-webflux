package com.minelsaygisever.weatherqueryservicewebflux.model.dto;

public record WeatherResponse(
        String location,
        Double temperature
) {}