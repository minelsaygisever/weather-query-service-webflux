package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.exception.WeatherCalculationException;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import com.minelsaygisever.weatherqueryservicewebflux.repository.WeatherQueryRepository;
import com.minelsaygisever.weatherqueryservicewebflux.service.provider.WeatherDataProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherQueryServiceTest {

    @Mock
    private WeatherDataProvider provider1; // Mock Provider 1

    @Mock
    private WeatherDataProvider provider2; // Mock Provider 2

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private WeatherQueryRepository weatherQueryRepository;

    @Mock
    private WeatherRequestAggregator weatherRequestAggregator;

    private WeatherQueryService weatherQueryService;

    @BeforeEach
    void setUp() {
        weatherQueryService = new WeatherQueryService(
                List.of(provider1, provider2),
                eventPublisher,
                weatherQueryRepository,
                weatherRequestAggregator
        );
    }

    /**
     * HELPER METHOD:
     * Puts the Aggregator into "Pass-Through" mode.
     * When the Service calls the Aggregator,
     * the Aggregator immediately executes the "fetcher" function without delay.
     */
    private void mockAggregatorToExecuteImmediately() {
        when(weatherRequestAggregator.getAggregatedWeather(any(), any()))
                .thenAnswer(invocation -> {
                    Function<Integer, Mono<WeatherResponse>> fetcher = invocation.getArgument(1);

                    // run the function immediately (assuming batch size = 1)
                    return fetcher.apply(1);
                });
    }

    // SCENARIO 1: Everything is fine, both providers returned data.
    // Expected: (10 + 20) / 2 = 15.0 should be returned.
    @Test
    void getWeather_WhenAllProvidersReturnData_ShouldReturnAverage() {
        mockAggregatorToExecuteImmediately();

        when(provider1.getPriority()).thenReturn(1);
        when(provider1.getCurrentTemperature("Istanbul")).thenReturn(Mono.just(10.0));

        when(provider2.getPriority()).thenReturn(2);
        when(provider2.getCurrentTemperature("Istanbul")).thenReturn(Mono.just(20.0));

        Mono<WeatherResponse> result = weatherQueryService.getWeather("Istanbul");

        StepVerifier.create(result)
                .expectNextMatches(response ->
                        response.temperature() == 15.0 &&
                                response.location().equals("Istanbul")
                )
                .verifyComplete();
    }

    // SCENARIO 2: Provider 1 worked, Provider 2 returned an error (empty).
    // Expectation: Should only return the data from Provider 1 (10.0). Average = 10.0
    @Test
    void getWeather_WhenOneProviderFails_ShouldReturnAvailableData() {
        mockAggregatorToExecuteImmediately();

        when(provider1.getPriority()).thenReturn(1);
        when(provider1.getCurrentTemperature("Istanbul")).thenReturn(Mono.just(10.0));

        when(provider2.getCurrentTemperature("Istanbul")).thenReturn(Mono.empty());

        Mono<WeatherResponse> result = weatherQueryService.getWeather("Istanbul");

        StepVerifier.create(result)
                .expectNextMatches(response -> response.temperature() == 10.0)
                .verifyComplete();
    }

    // SCENARIO 3: Neither provider returned data.
    // Expectation: Should throw a WeatherCalculationException.
    @Test
    void getWeather_WhenAllProvidersFail_ShouldThrowException() {
        mockAggregatorToExecuteImmediately();

        when(provider1.getCurrentTemperature("Istanbul")).thenReturn(Mono.empty());
        when(provider2.getCurrentTemperature("Istanbul")).thenReturn(Mono.empty());

        Mono<WeatherResponse> result = weatherQueryService.getWeather("Istanbul");

        StepVerifier.create(result)
                .expectError(WeatherCalculationException.class)
                .verify();
    }
}