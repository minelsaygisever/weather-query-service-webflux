package com.minelsaygisever.weatherqueryservicewebflux.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("weather_queries")
public record WeatherQuery(
        @Id Integer id,

        String location,

        @Column("service_1_temperature")
        Double service1Temperature,

        @Column("service_2_temperature")
        Double service2Temperature,

        @Column("request_count")
        Integer requestCount,

        @Column("created_at")
        LocalDateTime createdAt
) {
}