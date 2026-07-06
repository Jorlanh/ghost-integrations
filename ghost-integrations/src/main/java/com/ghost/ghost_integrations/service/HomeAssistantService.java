package com.ghost.ghost_integrations.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class HomeAssistantService {

    private final RestClient restClient;
    private final String baseUrl;
    private final String token;

    public HomeAssistantService(
            RestClient.Builder builder,
            @Value("${integration.home-assistant.base-url:}") String baseUrl,
            @Value("${integration.home-assistant.token:}") String token) {
        this.restClient = builder.build();
        this.baseUrl = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        this.token = token;
    }

    public Map<String, Object> callService(String domain, String service, Map<String, Object> payload) {
        if (baseUrl.isBlank() || token == null || token.isBlank()) {
            return Map.of("status", "SKIPPED", "message", "HOME_ASSISTANT_URL/HOME_ASSISTANT_TOKEN nao configurados.");
        }

        try {
            Map<?, ?> response = restClient.post()
                    .uri(baseUrl + "/api/services/" + domain + "/" + service)
                    .header("Authorization", "Bearer " + token)
                    .body(payload == null ? Map.of() : payload)
                    .retrieve()
                    .body(Map.class);
            return Map.of("status", "SUCCESS", "response", response == null ? Map.of() : response);
        } catch (Exception e) {
            return Map.of("status", "ERROR", "message", e.getMessage());
        }
    }
}
