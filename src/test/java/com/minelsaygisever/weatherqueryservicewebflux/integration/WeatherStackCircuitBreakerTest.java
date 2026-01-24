package com.minelsaygisever.weatherqueryservicewebflux.integration;

import com.minelsaygisever.weatherqueryservicewebflux.service.provider.WeatherStackProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import reactor.test.StepVerifier;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(port = 0))
@ActiveProfiles("test")
public class WeatherStackCircuitBreakerTest {
    @Autowired
    private WeatherStackProvider weatherStackProvider;

    @Test
    void shouldOpenCircuitBreaker_WhenErrorThresholdExceeded() {
        // WireMock stub (Persistent Error)
        stubFor(get(urlPathMatching("/current.*"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        // We specified Window Size 5
        // We are sending 5 faulty requests.
        for (int i = 0; i < 5; i++) {
            StepVerifier.create(weatherStackProvider.getCurrentTemperature("Istanbul"))
                    .expectNextCount(0)
                    .verifyComplete();
        }

        // CHECK
        verify(5, getRequestedFor(urlPathMatching("/current.*")));

        // The request must be blocked (Circuit Open)
        StepVerifier.create(weatherStackProvider.getCurrentTemperature("Istanbul"))
                .expectNextCount(0)
                .verifyComplete();

        // WireMock must have only received 5 requests so far
        verify(5, getRequestedFor(urlPathMatching("/current.*")));
    }
}
