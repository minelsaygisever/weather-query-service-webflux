package com.minelsaygisever.weatherqueryservicewebflux.service.provider;

import com.minelsaygisever.weatherqueryservicewebflux.model.enums.WeatherSource;
import reactor.core.publisher.Mono;

public interface WeatherDataProvider {
    WeatherSource getSource();
    int getPriority();

    Mono<Double> getCurrentTemperature(String location);
}
