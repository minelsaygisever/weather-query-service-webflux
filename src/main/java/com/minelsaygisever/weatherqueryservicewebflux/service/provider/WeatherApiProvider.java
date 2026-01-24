package com.minelsaygisever.weatherqueryservicewebflux.service.provider;

import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherProviderException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.external.WeatherApiResponse;
import com.minelsaygisever.weatherqueryservicewebflux.model.enums.WeatherSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherApiProvider implements WeatherDataProvider {

    private final WebClient webClient;

    private final ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory;

    @Value("${weather.api.url}")
    private String apiUrl;

    @Value("${weather.api.key}")
    private String apiKey;

    @Override
    public WeatherSource getSource() {
        return WeatherSource.WEATHER_API;
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public Mono<Double> getCurrentTemperature(String location) {
        URI uri = UriComponentsBuilder.fromUriString(apiUrl)
                .path("/v1/forecast.json")
                .queryParam("key", apiKey)
                .queryParam("q", location)
                .build()
                .toUri();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(WeatherApiResponse.class)
                .map(response -> {
                    if (response.current() == null) {
                        throw new WeatherProviderException(
                                getSource().getDisplayName(),
                                location,
                                "API response body or current data is null"
                        );
                    }
                    Double temp = response.current().tempC();
                    log.info("{} retrieved: {}C for {}", getSource().getDisplayName(), temp, location);
                    return temp;
                })
                .transform(it -> {
                    ReactiveCircuitBreaker rcb = circuitBreakerFactory.create("weatherApiCircuitBreaker");

                    return rcb.run(it, throwable -> {
                        log.warn("Circuit Breaker OPEN or Timeout for {}: {}", getSource().getDisplayName(), throwable.getMessage());
                        return Mono.empty();
                    });
                });
    }
}
