package com.minelsaygisever.weatherqueryservicewebflux.repository;

import com.minelsaygisever.weatherqueryservicewebflux.model.entity.WeatherQuery;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface WeatherQueryRepository extends R2dbcRepository<WeatherQuery, Integer> {

    /**
     * Finds weather queries by location.
     * Returns a Flux because there might be multiple log entries for "Istanbul".
     *
     * @param location The city name (e.g., "Istanbul")
     * @return A stream of WeatherQuery entities
     */
    Flux<WeatherQuery> findByLocation(String location);
}
