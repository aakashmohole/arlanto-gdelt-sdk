package org.arlanto.retry;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
public class HttpRetryCondition implements RetryCondition{

    @Override
    public boolean shouldRetry(Exception exception) {

        if (!(exception instanceof WebClientResponseException ex)) {
            return false;
        }

        int status = ex.getStatusCode().value();

        return status == 429 ||
                status == 500 ||
                status == 502 ||
                status == 503 ||
                status == 504;
    }
}
