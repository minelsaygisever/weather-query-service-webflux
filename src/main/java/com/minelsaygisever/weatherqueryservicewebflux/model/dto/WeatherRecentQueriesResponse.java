package com.minelsaygisever.weatherqueryservicewebflux.model.dto;

import java.time.LocalDateTime;

public record WeatherRecentQueriesResponse(
        Integer id,
        String location,
        Double service1Temp,
        Double service2Temp,
        Integer requestCount,
        LocalDateTime queriedAt
) {}