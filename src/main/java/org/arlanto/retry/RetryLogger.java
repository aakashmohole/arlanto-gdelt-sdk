package org.arlanto.retry;

public interface RetryLogger {
    void logRetry(int attempt, long delay, Exception exception);
}
