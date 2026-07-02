package org.arlanto.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class GdeltResponseParser {
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonNode parse(String json)
            throws JsonProcessingException {

        return mapper.readTree(json);

    }
}
