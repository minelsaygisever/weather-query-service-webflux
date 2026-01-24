package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherCalculationException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import com.minelsaygisever.weatherqueryservicewebflux.service.provider.WeatherDataProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherQueryService {

    private final List<WeatherDataProvider> weatherProviders;

    public Mono<WeatherResponse> getWeather(String location) {
        log.info("Getting weather for {} using {} providers", location, weatherProviders.size());

        return Flux.fromIterable(weatherProviders)
                .flatMap(provider -> provider.getCurrentTemperature(location)
                        .map(temp -> Map.entry(provider.getPriority(), temp))
                )
                .collectMap(Map.Entry::getKey, Map.Entry::getValue)
                .map(results -> {
                    double averageTemp = results.values().stream()
                            .mapToDouble(Double::doubleValue)
                            .average()
                            .orElseThrow(() -> new WeatherCalculationException(
                                    location,
                                    "Calculation failed: No temperature data available from any provider"
                            ));

                    return new WeatherResponse(location, averageTemp);
                });
    }
}
