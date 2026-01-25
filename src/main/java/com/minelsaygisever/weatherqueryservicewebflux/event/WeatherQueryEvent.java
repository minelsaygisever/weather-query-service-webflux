package com.minelsaygisever.weatherqueryservicewebflux.event;

import java.time.LocalDateTime;

public record WeatherQueryEvent(
        String location,
        Double service1Temp,
        Double service2Temp,
        Integer requestCount,
        LocalDateTime timestamp

) {}
