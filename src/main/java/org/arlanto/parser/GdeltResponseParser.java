package org.arlanto.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.arlanto.model.Event;
import org.arlanto.model.GdeltResponse;
import org.springframework.stereotype.Component;

@Component
public class GdeltResponseParser {
    private final ObjectMapper mapper = new ObjectMapper();


    public GdeltResponse parse(String json) throws Exception {

        JsonNode root = mapper.readTree(json);

        GdeltResponse response = new GdeltResponse();

        JsonNode articles = root.get("articles");

        if (articles == null || !articles.isArray()) {
            return response;
        }

        for (JsonNode article : articles) {

            Event event = new Event();

            event.setTitle(article.path("title").asText());
            event.setUrl(article.path("url").asText());
            event.setDomain(article.path("domain").asText());
            event.setLanguage(article.path("language").asText());
            event.setSourceCountry(article.path("sourcecountry").asText());
            event.setSeendate(article.path("seendate").asText());

            if (!article.path("tone").isMissingNode()
                    && !article.path("tone").isNull()) {

                event.setTone(article.path("tone").asDouble());
            }

            response.getEvents().add(event);
        }

        return response;
    }
}
