package com.minelsaygisever.weatherqueryservicewebflux.exception;

import lombok.Getter;

@Getter
public class WeatherProviderException extends RuntimeException {
    private final String providerName;
    private final String location;

    public WeatherProviderException(String providerName, String location, String message) {
        super(message);
        this.providerName = providerName;
        this.location = location;
    }
}
