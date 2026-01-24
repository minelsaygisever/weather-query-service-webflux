package com.minelsaygisever.weatherqueryservicewebflux.exception;

import lombok.Getter;

@Getter
public class WeatherCalculationException extends RuntimeException {
    private final String location;

    public WeatherCalculationException(String location, String message) {
        super(message);
        this.location = location;
    }
}
