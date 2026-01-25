package com.minelsaygisever.weatherqueryservicewebflux.repository;

import com.minelsaygisever.weatherqueryservicewebflux.config.DatabaseConfig;
import com.minelsaygisever.weatherqueryservicewebflux.model.entity.WeatherQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.r2dbc.test.autoconfigure.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Hooks;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

@DataR2dbcTest
@Import(DatabaseConfig.class) // config that runs Schema.sql
class WeatherQueryRepositoryTest {

    @Autowired
    private WeatherQueryRepository repository;

    @Autowired
    private DatabaseClient databaseClient;

    @BeforeEach
    void setUp() {
        // Clear the table before each test
        Hooks.onOperatorDebug();

        databaseClient.sql("TRUNCATE TABLE \"weather_queries\"")
                .fetch()
                .rowsUpdated()
                .as(StepVerifier::create)
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void save_ShouldPersistQuery_AndGenerateId() {
        // Given
        WeatherQuery query = new WeatherQuery(
                null,
                "Istanbul",
                15.5,
                16.0,
                1,
                LocalDateTime.now()
        );

        // When
        var result = repository.save(query);

        // Then
        StepVerifier.create(result)
                .expectNextMatches(saved ->
                        saved.id() != null && // ID must be created
                                saved.location().equals("Istanbul") &&
                                saved.service1Temperature() == 15.5
                )
                .verifyComplete();
    }

    @Test
    void findByLocation_ShouldReturnMatchingQueries() {
        // Given
        WeatherQuery q1 = new WeatherQuery(null, "Istanbul", 10.0, 10.5, 1, LocalDateTime.now());
        WeatherQuery q2 = new WeatherQuery(null, "Istanbul", 11.0, 11.5, 1, LocalDateTime.now());
        WeatherQuery q3 = new WeatherQuery(null, "Ankara", 5.0, 5.5, 1, LocalDateTime.now());

        repository.save(q1).block();
        repository.save(q2).block();
        repository.save(q3).block();

        // When
        var result = repository.findByLocationIgnoreCase("Istanbul", Pageable.unpaged());

        // Then
        StepVerifier.create(result)
                .expectNextCount(2)
                .verifyComplete();
    }

    @Test
    void findAllBy_ShouldReturnSortedAndPagedResults() {
        // Given
        WeatherQuery oldQuery = new WeatherQuery(null, "Istanbul", 10.0, 10.0, 1, LocalDateTime.now().minusHours(2));
        WeatherQuery midQuery = new WeatherQuery(null, "Ankara", 20.0, 20.0, 1, LocalDateTime.now().minusHours(1));
        WeatherQuery newQuery = new WeatherQuery(null, "Izmir", 30.0, 30.0, 1, LocalDateTime.now());

        repository.save(oldQuery).block();
        repository.save(midQuery).block();
        repository.save(newQuery).block();

        // When
        Pageable pageable = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = repository.findAllBy(pageable);

        // Then
        StepVerifier.create(result)
                .expectNextMatches(q -> q.location().equals("Izmir")) // The newest (Izmir)
                .expectNextMatches(q -> q.location().equals("Ankara")) // Next (Ankara)
                .verifyComplete();
    }
}
