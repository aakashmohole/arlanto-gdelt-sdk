package org.arlanto.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.arlanto.logging.LogUtil;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GeocodingService {
    private static final Logger logger = LogUtil.getLogger(GeocodingService.class);
    private final WebClient webClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Autowired
    public GeocodingService(WebClient webClient) {
        this.webClient = webClient;
    }

    public String reverseGeocode(double latitude, double longitude) {
        logger.info("Performing reverse geocoding for lat: {}, lon: {}", latitude, longitude);
        try {
            String url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=" + latitude + "&lon=" + longitude + "&zoom=10";
            
            String response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response != null && !response.isEmpty()) {
                JsonNode root = mapper.readTree(response);
                if (root.has("address")) {
                    JsonNode address = root.get("address");
                    if (address.has("city")) {
                        return address.get("city").asText();
                    } else if (address.has("state")) {
                        return address.get("state").asText();
                    } else if (address.has("country")) {
                        return address.get("country").asText();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to reverse geocode", e);
        }
        return null;
    }

    public String getResolvedAddress(double latitude, double longitude) {
        logger.info("Resolving address for lat: {}, lon: {}", latitude, longitude);
        try {
            String url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=" + latitude + "&lon=" + longitude + "&zoom=10";
            
            String response = webClient
                    .get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (response != null && !response.isEmpty()) {
                JsonNode root = mapper.readTree(response);
                if (root.has("display_name")) {
                    return root.get("display_name").asText();
                }
            }
        } catch (Exception e) {
            logger.error("Failed to resolve address", e);
        }
        return null;
    }
}
