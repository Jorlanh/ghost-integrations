package com.ghost.ghost_integrations.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class WeatherService {

    private final RestClient restClient;

    public WeatherService(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("https://api.open-meteo.com").build();
    }

    public Map<String, Object> current(double latitude, double longitude) {
        try {
            Map<?, ?> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m")
                            .queryParam("timezone", "auto")
                            .build())
                    .retrieve()
                    .body(Map.class);

            return Map.of(
                    "status", "SUCCESS",
                    "provider", "open-meteo",
                    "latitude", latitude,
                    "longitude", longitude,
                    "data", response == null ? Map.of() : response
            );
        } catch (Exception e) {
            return Map.of(
                    "status", "UNAVAILABLE",
                    "provider", "open-meteo",
                    "message", e.getMessage()
            );
        }
    }
}
