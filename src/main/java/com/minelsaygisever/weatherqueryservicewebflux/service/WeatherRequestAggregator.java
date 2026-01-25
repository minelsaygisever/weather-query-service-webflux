package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherRequestAggregator {

    // city-based active batches
    private final Map<String, BatchContext> activeBatches = new ConcurrentHashMap<>();

    @Value("${weather.aggregator.max-batch-size}")
    private int maxBatchSize;

    @Value("${weather.aggregator.batch-timeout-seconds}")
    private long batchTimeoutSeconds;

    private final MeterRegistry meterRegistry;

    /**
     *
     * This method handles the incoming request.
     * It either starts a new batch or adds to an existing one.
     *
     * @param location The location where the weather was requested
     * @param fetcher The function that will retrieve the actual data (coming from the Service)
     * @return The Mono that will return the result
     */
    public Mono<WeatherResponse> getAggregatedWeather(String location, Function<Integer, Mono<WeatherResponse>> fetcher) {
        // don't run it until someone subscribes
        return Mono.defer(() -> {
            Assert.hasText(location, "Location cannot be null or empty");

            if (maxBatchSize <= 0 || batchTimeoutSeconds <= 0) {
                return Mono.error(new IllegalStateException("Aggregator configuration is invalid!"));
            }

            String normalizedKey = location.trim().toLowerCase(Locale.ENGLISH);

            // computeIfAbsent works atomically
            // If there is a value for "Istanbul" in the map, it retrieves it
            // If not, it creates a new one, puts it in the map, and retrieves it
            BatchContext batch = activeBatches.computeIfAbsent(normalizedKey, key -> new BatchContext(key, fetcher));

            return batch.join();
        });
    }

    /**
     * An inner-class that manages the current waiting status for each city.
     */
    private class BatchContext {
        private final String locationKey;
        private final Function<Integer, Mono<WeatherResponse>> fetcher;

        // the "Channel" will distribute the results to those waiting
        private final Sinks.One<WeatherResponse> sink = Sinks.one();

        // number of waitings
        private final AtomicInteger counter = new AtomicInteger(0);

        // reference to cancel the timer
        private final Disposable timeoutTask;

        public BatchContext(String locationKey, Function<Integer, Mono<WeatherResponse>> fetcher) {
            this.locationKey = locationKey;
            this.fetcher = fetcher;

            log.info("Starting new batch for: {}", locationKey);

            // if this batch is still active (not executed) after 5 seconds, trigger it
            this.timeoutTask = Mono.delay(Duration.ofSeconds(batchTimeoutSeconds))
                    .subscribe(delay -> this.executeBatch("TIMEOUT"));
        }

        public Mono<WeatherResponse> join() {
            int currentCount = counter.incrementAndGet();
            log.debug("Request joined batch for {}. Total count: {}", locationKey, currentCount);

            if (currentCount >= maxBatchSize) {
                log.info("Max batch size reached for {}. Triggering immediately.", locationKey);
                executeBatch("MAX_SIZE");
            }

            // listen to this Sink
            return sink.asMono();
        }

        private void executeBatch(String reason) {
            boolean removed = activeBatches.remove(locationKey, this);

            if (!removed) {
                // if it hasn't been deleted, it means the batch has already run/been deleted
                return;
            }

            // cancel timer
            if (timeoutTask != null && !timeoutTask.isDisposed()) {
                timeoutTask.dispose();
            }

            int finalCount = counter.get();
            log.info("Executing batch for {} due to {}. Batch size: {}", locationKey, reason, finalCount);

            meterRegistry.summary("weather.aggregator.batch.size", "reason", reason, "location", locationKey)
                    .record(finalCount);

            try {
                // fetch the data and send it to Sink
                fetcher.apply(finalCount)
                        .subscribe(
                                successResult -> {
                                    log.info("Batch success. Broadcasting to users.");
                                    Sinks.EmitResult result = sink.tryEmitValue(successResult);
                                    if (result.isFailure()) {
                                        log.error("Failed to emit success value! Reason: {}", result);
                                    }
                                },
                                error -> {
                                    log.error("Batch failed asynchronously: {}", error.getMessage());
                                    Sinks.EmitResult result = sink.tryEmitError(error);
                                    if (result.isFailure()) {
                                        log.error("Failed to emit error! Reason: {}", result);
                                    }
                                }
                        );
            } catch (Exception e) {
                log.error("Batch failed synchronously (Unexpected): {}", e.getMessage());
                Sinks.EmitResult result = sink.tryEmitError(e);

                if (result.isFailure()) {
                    log.error("Failed to emit error to sink! Reason: {}", result);
                }
            }
        }
    }
}
