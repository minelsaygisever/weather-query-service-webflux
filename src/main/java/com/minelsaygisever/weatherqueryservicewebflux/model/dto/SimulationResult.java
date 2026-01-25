package com.minelsaygisever.weatherqueryservicewebflux.model.dto;

public record SimulationResult(
        String location,
        int totalRequests,
        int successfulResponses,
        long totalDurationMs,
        Double sampleTemperature
) {}