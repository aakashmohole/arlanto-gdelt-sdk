package org.arlanto.config;

public class SdkConfiguration {
    private int pollInterval;
    private int maxRetry;
    private boolean enableHeadlessBrowser;

    public void setPollInterval(int pollInterval) {
        this.pollInterval = pollInterval;
    }

    public void setMaxRetry(int maxRetry) {
        this.maxRetry = maxRetry;
    }

    public void setEnableHeadlessBrowser(boolean enableHeadlessBrowser) {
        this.enableHeadlessBrowser = enableHeadlessBrowser;
    }

    public int getPollInterval() {
        return pollInterval;
    }

    public int getMaxRetry() {
        return maxRetry;
    }

    public boolean isEnableHeadlessBrowser() {
        return enableHeadlessBrowser;
    }
}
