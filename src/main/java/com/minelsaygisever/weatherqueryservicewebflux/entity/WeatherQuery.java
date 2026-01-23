package com.minelsaygisever.weatherqueryservicewebflux.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("weather_queries")
public class WeatherQuery {
    @Id
    private Integer id;

    @Column("location")
    private String location;

    @Column("service_1_temperature")
    private Double service1Temperature;

    @Column("service_2_temperature")
    private Double service2Temperature;

    @Column("request_count")
    private Integer requestCount;

    @Column("created_at")
    private LocalDateTime createdAt;
}