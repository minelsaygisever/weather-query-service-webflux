package com.minelsaygisever.weatherqueryservicewebflux.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(WeatherProviderException.class)
    public ResponseEntity<Map<String, Object>> handleProviderException(WeatherProviderException ex) {
        log.error("Provider Error: {} for location {}", ex.getMessage(), ex.getLocation());

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error", "External Provider Error",
                        "message", ex.getMessage(),
                        "location", ex.getLocation(),
                        "timestamp", LocalDateTime.now()
                ));
    }

    @ExceptionHandler(WeatherCalculationException.class)
    public ResponseEntity<Map<String, Object>> handleCalculationException(WeatherCalculationException ex) {
        log.error("Calculation Error: {} for location {}", ex.getMessage(), ex.getLocation());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Calculation Failed",
                        "message", ex.getMessage(),
                        "location", ex.getLocation(),
                        "timestamp", LocalDateTime.now()
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        log.error("Unexpected Error: ", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An unexpected error occurred", "details", ex.getMessage()));
    }
}
