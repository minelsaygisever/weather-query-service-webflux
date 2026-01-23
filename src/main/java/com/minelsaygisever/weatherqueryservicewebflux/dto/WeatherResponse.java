package com.minelsaygisever.weatherqueryservicewebflux.dto;

public record WeatherResponse(
        String location,
        double temperature
) {}
