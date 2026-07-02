package org.arlanto.retry;

public class RetryPolicy {
    private int maxAttempts;

    private long initialDelay;

    private long maxDelay;

    public RetryPolicy(int maxAttempts,
                       long initialDelay,
                       long maxDelay) {

        this.maxAttempts = maxAttempts;
        this.initialDelay = initialDelay;
        this.maxDelay = maxDelay;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getInitialDelay() {
        return initialDelay;
    }

    public long getMaxDelay() {
        return maxDelay;
    }
}
