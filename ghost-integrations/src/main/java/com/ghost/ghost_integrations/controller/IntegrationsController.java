package com.ghost.ghost_integrations.controller;

import com.ghost.ghost_integrations.service.HomeAssistantService;
import com.ghost.ghost_integrations.service.KnowledgeSyncService;
import com.ghost.ghost_integrations.service.MapsService;
import com.ghost.ghost_integrations.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/integrations")
public class IntegrationsController {

    private final WeatherService weatherService;
    private final MapsService mapsService;
    private final KnowledgeSyncService knowledgeSyncService;
    private final HomeAssistantService homeAssistantService;

    public IntegrationsController(
            WeatherService weatherService,
            MapsService mapsService,
            KnowledgeSyncService knowledgeSyncService,
            HomeAssistantService homeAssistantService) {
        this.weatherService = weatherService;
        this.mapsService = mapsService;
        this.knowledgeSyncService = knowledgeSyncService;
        this.homeAssistantService = homeAssistantService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(Map.of(
                "status", "ONLINE",
                "weather", "open-meteo",
                "maps", "openstreetmap",
                "knowledge", "notion/obsidian configurable",
                "iot", "home-assistant configurable"
        ));
    }

    @GetMapping("/weather/current")
    public ResponseEntity<Map<String, Object>> weather(
            @RequestParam(defaultValue = "-12.9714") double latitude,
            @RequestParam(defaultValue = "-38.5014") double longitude) {
        return ResponseEntity.ok(weatherService.current(latitude, longitude));
    }

    @GetMapping("/maps/route")
    public ResponseEntity<Map<String, Object>> route(
            @RequestParam String destination,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude) {
        return ResponseEntity.ok(mapsService.routeLink(destination, latitude, longitude));
    }

    @PostMapping("/knowledge/save")
    public ResponseEntity<Map<String, Object>> saveKnowledge(@RequestBody KnowledgeRequest request) {
        return ResponseEntity.ok(knowledgeSyncService.save(request.title(), request.content()));
    }

    @PostMapping("/iot/home-assistant/{domain}/{service}")
    public ResponseEntity<Map<String, Object>> homeAssistant(
            @PathVariable String domain,
            @PathVariable String service,
            @RequestBody(required = false) Map<String, Object> payload) {
        return ResponseEntity.ok(homeAssistantService.callService(domain, service, payload));
    }

    public record KnowledgeRequest(String title, String content) {
    }
}
