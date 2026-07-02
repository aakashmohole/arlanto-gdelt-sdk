package org.arlanto.client;

import org.arlanto.logging.LogUtil;
import org.arlanto.model.GdeltRequest;
import org.arlanto.model.GdeltResponse;
import org.arlanto.parser.GdeltResponseParser;
import org.arlanto.retry.RetryExecutor;
import org.arlanto.retry.RetryPolicy;
import org.arlanto.constants.SdkConstants;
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
    private final GdeltResponseParser parser;
    private final RetryExecutor retryExecutor;


    @Autowired
    public GdeltHttpClient(WebClient webClient, GdeltRequestBuilder builder, GdeltResponseParser parser, RetryExecutor retryExecutor) {
        this.webClient = webClient;
        this.builder = builder;
        this.parser = parser;
        this.retryExecutor = retryExecutor;
    }

    @Override
    public GdeltResponse fetchEvents(GdeltRequest request) {
        String url = builder.build(request);

        logger.info("Calling GDELT API...");

        String response;
        try {
            RetryPolicy policy = new RetryPolicy(
                    SdkConstants.MAX_RETRY,
                    SdkConstants.INITIAL_DELAY,
                    SdkConstants.MAX_DELAY
            );

            response = retryExecutor.execute(() -> 
                webClient
                        .get()
                        .uri(url)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(),
                policy
            );
        } catch (Exception e) {
            throw new org.arlanto.exception.GdeltException("API call failed after retries", e);
        }

        logger.info("Response received");

        try {
            return parser.parse(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
