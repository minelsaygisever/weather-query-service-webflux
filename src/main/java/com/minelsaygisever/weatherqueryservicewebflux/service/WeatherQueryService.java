package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.event.WeatherQueryEvent;
import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherCalculationException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import com.minelsaygisever.weatherqueryservicewebflux.service.provider.WeatherDataProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherQueryService {

    private final List<WeatherDataProvider> weatherProviders;
    private final ApplicationEventPublisher eventPublisher;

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

                    WeatherQueryEvent event = new WeatherQueryEvent(
                            location,
                            results.get(1),
                            results.get(2),
                            1, // TODO: Change after batch implementation
                            LocalDateTime.now()
                    );

                    eventPublisher.publishEvent(event);
                    return new WeatherResponse(location, averageTemp);
                });
    }
}
