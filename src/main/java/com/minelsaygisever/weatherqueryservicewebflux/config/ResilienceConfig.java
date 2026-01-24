package com.minelsaygisever.weatherqueryservicewebflux.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ResilienceConfig {

    @Value("${resilience.default.sliding-window-size}")
    private int slidingWindowSize;

    @Value("${resilience.default.failure-rate-threshold}")
    private float failureRateThreshold;

    @Value("${resilience.default.wait-duration-seconds}")
    private long waitDurationSeconds;

    @Value("${resilience.default.permitted-calls-half-open}")
    private int permittedCallsHalfOpen;

    @Value("${resilience.default.timeout-seconds}")
    private long timeoutSeconds;

    @Bean
    public Customizer<ReactiveResilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .slidingWindowSize(slidingWindowSize)
                        .failureRateThreshold(failureRateThreshold)
                        .waitDurationInOpenState(Duration.ofSeconds(waitDurationSeconds))
                        .permittedNumberOfCallsInHalfOpenState(permittedCallsHalfOpen)
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(timeoutSeconds))
                        .build())
                .build());
    }
}
