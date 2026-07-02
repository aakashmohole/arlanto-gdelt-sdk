package org.arlanto.client;

import org.arlanto.model.GdeltRequest;
import org.arlanto.service.GeocodingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GdeltRequestBuilder {

    private final GeocodingService geocodingService;

    @Autowired
    public GdeltRequestBuilder(GeocodingService geocodingService) {
        this.geocodingService = geocodingService;
    }

    public String build(GdeltRequest request){
        String region = request.getRegion();
        String query;

        if (region != null && !region.trim().isEmpty()) {
            // Validate the supplied region against coordinates
            String resolvedAddress = geocodingService.getResolvedAddress(request.getLatitude(), request.getLongitude());
            if (resolvedAddress != null) {
                if (!resolvedAddress.toLowerCase().contains(region.toLowerCase())) {
                    throw new org.arlanto.exception.GdeltException(
                            "Validation failed: Provided region '" + region + "' does not match coordinates ("
                                    + request.getLatitude() + ", " + request.getLongitude() + ") which resolved to '" + resolvedAddress + "'"
                    );
                }
            }
            query = region;
        } else {
            // If region is null, use the reverse geocoder to find country/state/city
            query = geocodingService.reverseGeocode(request.getLatitude(), request.getLongitude());
            if (query == null || query.trim().isEmpty()) {
                throw new org.arlanto.exception.GdeltException("Region is null and reverse geocoding failed to resolve coordinates.");
            }
        }

        return UriComponentsBuilder
                .fromPath("/api/v2/doc/doc")
                .queryParam("query", query)
                .queryParam("mode", "ArtList")
                .queryParam("format", "json")
                .queryParam("maxrecords", 50)
                .build()
                .toUriString();
    }
}
