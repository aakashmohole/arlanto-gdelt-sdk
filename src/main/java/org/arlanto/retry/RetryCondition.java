package org.arlanto.retry;

public interface RetryCondition {
    boolean shouldRetry(Exception exception);
}
