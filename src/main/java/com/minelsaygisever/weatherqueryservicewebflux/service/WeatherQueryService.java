package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.event.WeatherQueryEvent;
import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherCalculationException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherRecentQueriesResponse;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import com.minelsaygisever.weatherqueryservicewebflux.model.entity.WeatherQuery;
import com.minelsaygisever.weatherqueryservicewebflux.repository.WeatherQueryRepository;
import com.minelsaygisever.weatherqueryservicewebflux.service.provider.WeatherDataProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
    private final WeatherQueryRepository weatherQueryRepository;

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

    public Flux<WeatherRecentQueriesResponse> getRecentQueries(String location, int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Flux<WeatherQuery> queryFlux;

        if (location != null && !location.isBlank()) {
            queryFlux = weatherQueryRepository.findByLocation(location, pageable);
        } else {
            queryFlux = weatherQueryRepository.findAllBy(pageable);
        }

        return queryFlux
                .map(entity -> new WeatherRecentQueriesResponse(
                        entity.id(),
                        entity.location(),
                        entity.service1Temperature(),
                        entity.service2Temperature(),
                        entity.requestCount(),
                        entity.createdAt()
                ));
    }
}
