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
    private final org.arlanto.config.SdkConfiguration sdkConfig;
    private final PlaywrightGdeltClient playwrightClient;


    @Autowired
    public GdeltHttpClient(WebClient webClient, 
                           GdeltRequestBuilder builder, 
                           GdeltResponseParser parser, 
                           RetryExecutor retryExecutor,
                           org.arlanto.config.SdkConfiguration sdkConfig,
                           PlaywrightGdeltClient playwrightClient) {
        this.webClient = webClient;
        this.builder = builder;
        this.parser = parser;
        this.retryExecutor = retryExecutor;
        this.sdkConfig = sdkConfig;
        this.playwrightClient = playwrightClient;
    }

    @Override
    public GdeltResponse fetchEvents(GdeltRequest request) {
        String url = builder.build(request);

        logger.info("Calling GDELT API...");

        String response;
        if (sdkConfig.isEnableHeadlessBrowser()) {
            response = playwrightClient.fetchWithBrowser(url);
        } else {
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
                logger.warn("HTTP call failed after retries. Falling back to Playwright headless browser...", e);
                try {
                    response = playwrightClient.fetchWithBrowser(url);
                } catch (Exception ex) {
                    throw new org.arlanto.exception.GdeltException("Both standard request and Playwright fallback failed", ex);
                }
            }
        }

        logger.info("Response received");

        try {
            return parser.parse(response);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
