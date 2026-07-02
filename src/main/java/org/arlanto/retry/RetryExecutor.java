package org.arlanto.retry;

import org.springframework.stereotype.Component;

@Component
public class RetryExecutor {

    private final RetryCondition retryCondition;

    private final BackoffStrategy backoffStrategy;

    private final RetryLogger retryLogger;

    public RetryExecutor(RetryCondition retryCondition,
                         BackoffStrategy backoffStrategy,
                         RetryLogger retryLogger) {

        this.retryCondition = retryCondition;
        this.backoffStrategy = backoffStrategy;
        this.retryLogger = retryLogger;
    }

    public <T> T execute(RetryableTask<T> task,
                         RetryPolicy policy) throws Exception {

        int attempt = 1;

        while (true) {

            try {

                return task.execute();

            } catch (Exception ex) {

                if (attempt >= policy.getMaxAttempts()
                        || !retryCondition.shouldRetry(ex)) {

                    throw ex;
                }

                long delay = backoffStrategy.getDelay(attempt, policy);

                retryLogger.logRetry(attempt, delay, ex);

                Thread.sleep(delay);

                attempt++;
            }
        }
    }
}