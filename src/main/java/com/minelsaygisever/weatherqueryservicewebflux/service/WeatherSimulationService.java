package com.minelsaygisever.weatherqueryservicewebflux.service;

import com.minelsaygisever.weatherqueryservicewebflux.model.dto.SimulationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class WeatherSimulationService {

    private final WeatherQueryService weatherQueryService;

    /**
     * manages concurrent request simulation
     */
    public Mono<SimulationResult> simulateBatchRequests(String city, int count) {
        log.info("Simulation Service: Triggering {} requests for {}", count, city);

        long startTime = System.currentTimeMillis();
        AtomicInteger successCount = new AtomicInteger(0);

        return Flux.range(1, count)
                // flatMap -> concurrency
                .flatMap(i -> weatherQueryService.getWeather(city)
                        .doOnNext(response -> successCount.incrementAndGet())
                        .subscribeOn(Schedulers.parallel())
                )
                .collectList()
                .map(responses -> {
                    long duration = System.currentTimeMillis() - startTime;
                    Double sampleTemp = responses.isEmpty() ? null : responses.getFirst().temperature();

                    return new SimulationResult(
                            city,
                            count,
                            successCount.get(),
                            duration,
                            sampleTemp
                    );
                });
    }
}