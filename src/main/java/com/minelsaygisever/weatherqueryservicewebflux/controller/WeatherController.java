package com.minelsaygisever.weatherqueryservicewebflux.controller;

import com.minelsaygisever.weatherqueryservicewebflux.dto.WeatherResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @GetMapping
    public Mono<WeatherResponse> getWeather(@RequestParam("q") String location) {
        // TODO: hardcoded response
        return Mono.just(new WeatherResponse(location, 25.5));
    }
}