package com.minelsaygisever.weatherqueryservicewebflux.controller;

import com.minelsaygisever.weatherqueryservicewebflux.controller.api.WeatherApi;
import com.minelsaygisever.weatherqueryservicewebflux.model.dto.WeatherResponse;
import com.minelsaygisever.weatherqueryservicewebflux.service.WeatherQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class WeatherController implements WeatherApi {
    private final WeatherQueryService weatherQueryService;

    @Override
    public Mono<ResponseEntity<WeatherResponse>> getWeather(String location) {
        return weatherQueryService.getWeather(location)
                .map(ResponseEntity::ok);
    }
}