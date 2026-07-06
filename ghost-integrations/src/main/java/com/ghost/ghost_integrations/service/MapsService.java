package com.ghost.ghost_integrations.service;

import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Service
public class MapsService {

    public Map<String, Object> routeLink(String destination, Double latitude, Double longitude) {
        String encodedDestination = UriUtils.encode(destination == null ? "" : destination, StandardCharsets.UTF_8);
        String link;
        if (latitude != null && longitude != null) {
            link = "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route="
                    + latitude + "%2C" + longitude + "%3B" + encodedDestination;
        } else {
            link = "https://www.openstreetmap.org/search?query=" + encodedDestination;
        }

        return Map.of(
                "status", "SUCCESS",
                "provider", "openstreetmap",
                "destination", destination == null ? "" : destination,
                "link", link
        );
    }
}
