package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

class WeatherRequestAggregatorTest {

    private WeatherRequestAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new WeatherRequestAggregator(new SimpleMeterRegistry());
        ReflectionTestUtils.setField(aggregator, "maxBatchSize", 3);
        ReflectionTestUtils.setField(aggregator, "batchTimeoutSeconds", 5L);
    }

    // SCENARIO 1: Timeout Test
    @Test
    void shouldTriggerBatch_WhenTimeoutOccurs() {
        // Mock Fetcher: will increment the counter when called
        AtomicInteger fetcherCallCount = new AtomicInteger(0);
        Function<Integer, Mono<WeatherResponse>> fetcher = (batchSize) -> {
            fetcherCallCount.incrementAndGet();
            return Mono.just(new WeatherResponse("Istanbul", 20.0));
        };

        StepVerifier.withVirtualTime(() -> aggregator.getAggregatedWeather("Istanbul", fetcher))
                .expectSubscription() // subscribed
                .expectNoEvent(Duration.ofSeconds(4)) // 4 seconds passed, nothing happened
                .thenAwait(Duration.ofSeconds(1)) // 1 more second passed (Total 5)
                .expectNextMatches(resp -> resp.temperature() == 20.0) // the response should come now
                .verifyComplete();

        // fetcher must have been called only once
        assertThat(fetcherCallCount.get()).isEqualTo(1);
    }

    // SCENARIO 2: Max Batch Size Test
    @Test
    void shouldTriggerImmediately_WhenBatchSizeReached() {
        AtomicInteger fetcherCallCount = new AtomicInteger(0);
        Function<Integer, Mono<WeatherResponse>> fetcher = (batchSize) -> {
            fetcherCallCount.incrementAndGet();
            assertThat(batchSize).isEqualTo(3);
            return Mono.just(new WeatherResponse("Ankara", 15.0));
        };

        // 3 parallel requests
        Mono<WeatherResponse> req1 = aggregator.getAggregatedWeather("Ankara", fetcher);
        Mono<WeatherResponse> req2 = aggregator.getAggregatedWeather("Ankara", fetcher);
        Mono<WeatherResponse> req3 = aggregator.getAggregatedWeather("Ankara", fetcher);

        StepVerifier.create(Flux.merge(req1, req2, req3))
                .expectNextCount(3) // All 3 should receive the response
                .verifyComplete();

        // fetcher should be called ONLY ONCE
        assertThat(fetcherCallCount.get()).isEqualTo(1);
    }

    // SCENARIO 3: Error Condition
    // if Fetcher throws an error, everyone waiting should receive the error
    @Test
    void shouldPropagateError_ToAllSubscribers() {
        Function<Integer, Mono<WeatherResponse>> faultyFetcher = (size) ->
                Mono.error(new RuntimeException("API Down"));

        Mono<WeatherResponse> req1 = aggregator.getAggregatedWeather("Izmir", faultyFetcher);
        Mono<WeatherResponse> req2 = aggregator.getAggregatedWeather("Izmir", faultyFetcher);

        StepVerifier.withVirtualTime(() -> Flux.merge(req1, req2))
                .expectSubscription()
                .thenAwait(Duration.ofSeconds(5)) // Time expired, it ran and received an error.
                .expectErrorMatches(t -> t.getMessage().equals("API Down")) // They should both get the same error
                .verify();
    }

    // SCENARIO 4: Separation Between Different Cities
    // Istanbul and Ankara should not affect each other (Isolation)
    @Test
    void shouldIsolateDifferentLocations() {
        aggregator.getAggregatedWeather("Istanbul", size -> Mono.just(new WeatherResponse("Istanbul", 10.0)))
                .subscribe();

        aggregator.getAggregatedWeather("Ankara", size -> Mono.just(new WeatherResponse("Ankara", 5.0)))
                .subscribe();

        // use Reflection to look inside the map and verify that there are two separate records
        @SuppressWarnings("unchecked")
        Map<String, Object> activeBatches = (Map<String, Object>) ReflectionTestUtils.getField(aggregator, "activeBatches");

        assertThat(activeBatches).hasSize(2);
        assertThat(activeBatches).containsKey("istanbul");
        assertThat(activeBatches).containsKey("ankara");
    }
}
