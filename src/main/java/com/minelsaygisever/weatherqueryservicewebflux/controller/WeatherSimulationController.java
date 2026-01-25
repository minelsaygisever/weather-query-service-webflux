package com.minelsaygisever.weatherqueryservicewebflux.controller;

import com.minelsaygisever.weatherqueryservicewebflux.controller.api.WeatherSimulationApi;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.SimulationResult;
import com.minelsaygisever.weatherqueryservicewebflux.service.WeatherSimulationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@Slf4j
public class WeatherSimulationController implements WeatherSimulationApi {

    private final WeatherSimulationService simulationService;

    @Override
    public Mono<SimulationResult> triggerBatchRequest(String city, int count) {
        return simulationService.simulateBatchRequests(city, count);
    }
}
