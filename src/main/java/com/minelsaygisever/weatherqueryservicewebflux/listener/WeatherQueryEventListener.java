package com.minelsaygisever.weatherqueryservicewebflux.listener;

import com.minelsaygisever.weatherqueryservicewebflux.event.WeatherQueryEvent;
import com.minelsaygisever.weatherqueryservicewebflux.model.entity.WeatherQuery;
import com.minelsaygisever.weatherqueryservicewebflux.repository.WeatherQueryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import reactor.core.scheduler.Schedulers;

@Component
@RequiredArgsConstructor
@Slf4j
public class WeatherQueryEventListener {

    private final WeatherQueryRepository repository;

    @EventListener
    public void handleWeatherQueryEvent(WeatherQueryEvent event) {
        WeatherQuery entity = new WeatherQuery(
                null, // ID: auto-increment
                event.location(),
                event.service1Temp(),
                event.service2Temp(),
                event.requestCount(),
                event.timestamp()
        );

        // ASYNC LOGGING (Fire-and-Forget)
        repository.save(entity)
                .subscribeOn(Schedulers.boundedElastic())
                .subscribe(
                        saved -> log.info("Async Log Saved: ID={} for Location={}", saved.id(), saved.location()),
                        error -> log.error("Async Log Failed: {}", error.getMessage())
                );
    }
}