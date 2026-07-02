package org.arlanto.retry;

import org.arlanto.logging.LogUtil;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class DefaultRetryLogger implements  RetryLogger {
    private static final Logger logger =
            LogUtil.getLogger(DefaultRetryLogger.class);

    @Override
    public void logRetry(int attempt,
                         long delay,
                         Exception exception) {

        logger.warn(
                "Retry attempt {} after {} ms. Reason: {}",
                attempt,
                delay,
                exception.getMessage()
        );
    }
}
