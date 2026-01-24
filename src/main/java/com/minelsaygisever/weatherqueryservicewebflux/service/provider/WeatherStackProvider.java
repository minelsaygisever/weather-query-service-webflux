package com.minelsaygisever.weatherqueryservicewebflux.service.provider;

import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherProviderException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.external.WeatherStackResponse;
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
public class WeatherStackProvider implements WeatherDataProvider {

    private final WebClient webClient;

    private final ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory;

    @Value("${weatherstack.api.url}")
    private String apiUrl;

    @Value("${weatherstack.api.key}")
    private String apiKey;

    @Override
    public WeatherSource getSource() {
        return WeatherSource.WEATHER_STACK;
    }

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public Mono<Double> getCurrentTemperature(String location) {
        URI uri = UriComponentsBuilder.fromUriString(apiUrl)
                .path("/current")
                .queryParam("access_key", apiKey)
                .queryParam("query", location)
                .build()
                .toUri();

        return webClient.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(WeatherStackResponse.class)
                .map(response -> {
                    if (response.current() == null) {
                        throw new WeatherProviderException(
                                getSource().getDisplayName(),
                                location,
                                "Response body is valid but 'current' data is missing!"
                        );
                    }

                    Double temp = response.current().temperature();
                    log.info("{} retrieved: {}C for {}", getSource().getDisplayName(), temp, location);
                    return temp;
                })
                .transform(it -> {
                    ReactiveCircuitBreaker rcb = circuitBreakerFactory.create("weatherStackCircuitBreaker");
                    return rcb.run(it, throwable -> {
                        log.warn("Circuit Breaker OPEN or Timeout for {}: {}", getSource().getDisplayName(), throwable.getMessage());
                        return Mono.empty();
                    });
                });
    }
}