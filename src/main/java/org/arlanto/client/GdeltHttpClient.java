package org.arlanto.client;

import org.arlanto.logging.LogUtil;
import org.arlanto.model.GdeltRequest;
import org.arlanto.model.GdeltResponse;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class GdeltHttpClient implements GdeltClient{
    private static final Logger logger =
            LogUtil.getLogger(GdeltHttpClient.class);

    private final WebClient webClient;
    private final GdeltRequestBuilder builder;


    @Autowired
    public GdeltHttpClient(WebClient webClient, GdeltRequestBuilder builder) {
        this.webClient = webClient;
        this.builder = builder;
    }

    @Override
    public GdeltResponse fetchEvents(GdeltRequest request) {
        String url = builder.build(request);

        logger.info("Calling GDELT API...");

        String response = webClient

                .get()

                .uri(url)

                .retrieve()

                .bodyToMono(String.class)

                .block();

        logger.info("Response received");

        return new GdeltResponse();
    }
}
