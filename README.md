# 🌤️ Reactive Weather Query Service

A high-performance, non-blocking, and event-driven microservice built with **Spring WebFlux**. This project demonstrates advanced reactive patterns, including a custom **Request Aggregator** to optimize external API calls, comprehensive observability with **Prometheus & Grafana**, and reactive database access using **R2DBC**.

---

## Key Features

* **Reactive & Non-Blocking:** Built entirely on Project Reactor (Mono/Flux) for high throughput and low latency.
* **Request Aggregation (Batching):** Implements a smart `Aggregator Pattern`. If 50 users request weather for "Istanbul" simultaneously, the service groups them into a single (or few) batches, significantly reducing external API costs and overhead.
* **Resilience:** Includes timeout handling, input normalization, and defensive reactive coding (`Mono.defer`, `Signal` handling).
* **Load Simulation:** Built-in simulation endpoint (`/api/v1/simulation`) to trigger high-concurrency scenarios and stress-test the aggregator logic.
* **Observability:** Full integration with **Micrometer**, **Prometheus**, and **Grafana**. Tracks custom metrics like `batch_size` and `response_time`.
* **Async Auditing:** Uses Spring Events to asynchronously log query history to an H2/PostgreSQL database without blocking the response.

---

## Tech Stack

* **Core:** Java 21, Spring Boot 4.x (WebFlux)
* **Reactive:** Project Reactor (Mono/Flux)
* **Cloud & Resilience:** Spring Cloud 2025.x, Resilience4j (Circuit Breaker)
* **Data:** Spring Data R2DBC, H2 Database (Native R2DBC)
* **Documentation:** SpringDoc OpenAPI 3.x (Swagger UI)
* **Observability:** Prometheus, Grafana, Micrometer
* **Infrastructure:** Docker, Docker Compose
* **Testing:** JUnit 5, WireMock 4.x, Reactor Test
* **Tools:** Lombok, MapStruct
---

## Architecture: The Aggregator Pattern

The core highlight of this project is the `WeatherRequestAggregator`.

1.  **Incoming Requests:** Multiple user requests for the same city arrive concurrently.
2.  **Buffering:** Instead of hitting the external API immediately, requests join a `BatchContext`.
3.  **Trigger Conditions:** The batch executes when either:
    * **Max Size Reached:** The bucket fills up (e.g., 10 requests).
    * **Timeout Reached:** The max wait time elapses (e.g., 500ms).
4.  **Broadcasting:** A single result is fetched and broadcasted to all waiting subscribers (`Sinks.Many`).

---

## Configuration

To run this application, you need to obtain API keys from the supported weather providers.

### Getting API Keys

Both providers offer **free tiers** that are sufficient for testing this project.

1.  **[WeatherAPI.com](https://www.weatherapi.com/)**:
    * Sign up for a free account.
    * Copy your API Key from the dashboard.
    * *Note:* The free plan has monthly request limits.

2.  **[Weatherstack](https://weatherstack.com/)**:
    * Sign up for the "Free" plan.
    * Copy your API Access Key.
    * *Note:* The free version implies request limits and usually supports HTTP (not HTTPS) for the base URL.


### Setup Environment Variables

1.  Create a file named `.env` in the root directory of the project.
2.  Paste the configuration below and replace the placeholders with your actual keys:

```properties
# .env file content

# WeatherAPI.com Configuration
WEATHER_API_KEY=your_weatherapi_key_here
WEATHER_API_URL=http://api.weatherapi.com

# WeatherStack Configuration
WEATHERSTACK_KEY=your_weatherstack_key_here
WEATHERSTACK_URL=http://api.weatherstack.com
```

---

## Running with Docker

You can spin up the entire stack (App + Prometheus + Grafana) with a single command.

1.  **Build and Start:**
    ```bash
    docker-compose up -d --build
    ```

2.  **Access the Services:**
    * **Weather Service:** `http://localhost:8080`
    * **Swagger UI (API Docs):** `http://localhost:8080/swagger-ui.html`
    * **Grafana Dashboard:** `http://localhost:3000` (User: `admin`, Pass: `admin`)
    * **Prometheus:** `http://localhost:9090`

---

## API Endpoints

For comprehensive documentation and to test the endpoints interactively, please visit the **[Swagger UI](http://localhost:8080/swagger-ui.html)**.

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/weather/{location}` | Get current weather (Aggregated) |
| `GET` | `/api/v1/weather/history` | Stream search history (Reactive) |
| `GET` | `/api/v1/simulation/batch` | Trigger load simulation |
| `GET` | `/actuator/prometheus` | Metrics for Prometheus |

---

## Simulation & Testing

To see the **Aggregator** in action, use the built-in simulation endpoint. This spawns concurrent requests to verify batching.

**Example: Send 50 concurrent requests for Istanbul**

```bash
curl "http://localhost:8080/api/v1/simulation/batch?city=Istanbul&count=50"
```

**Expected Result (JSON):**
```json
{
  "location": "Istanbul",
  "totalRequests": 50,
  "successfulResponses": 50,
  "totalDurationMs": 250,
  "sampleTemperature": 18.5
}
```

*Check the application logs to see the batch size (e.g., `Batch size: 7`).*

---

## Monitoring (Grafana)

A custom dashboard is available to visualize the system's efficiency.

**Key Metrics to Watch:**
* **Max Batch Size:** Shows the peak number of requests grouped into a single call.
* **Average Efficiency:** (Total Requests / Total External Calls).
* **Trigger Reason:** Pie chart showing `MAX_SIZE` vs `TIMEOUT` triggers.

**Custom Metric Name:** `weather_aggregator_batch_size`