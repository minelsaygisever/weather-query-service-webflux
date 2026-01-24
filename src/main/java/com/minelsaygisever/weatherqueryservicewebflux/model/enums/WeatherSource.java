package com.minelsaygisever.weatherqueryservicewebflux.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WeatherSource {
    WEATHER_API("WeatherAPI"),
    WEATHER_STACK("WeatherStack");

    private final String displayName;
}
