package org.arlanto.client;

import org.arlanto.model.GdeltRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GdeltRequestBuilder {
    public String build(GdeltRequest request){
        return UriComponentsBuilder
                .fromPath("/api/v2/doc/doc")
                .queryParam("query",
                        "near:" +
                                request.getLatitude() +
                                "," +
                                request.getLongitude())
                .queryParam("mode", "ArtList")

                .queryParam("format", "json")

                .queryParam("maxrecords", 50)

                .build()

                .toUriString();
    }
}
