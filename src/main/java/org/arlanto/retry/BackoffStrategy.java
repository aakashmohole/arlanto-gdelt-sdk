package org.arlanto.retry;

public interface BackoffStrategy {
    long getDelay(int attempt, RetryPolicy policy);
}
