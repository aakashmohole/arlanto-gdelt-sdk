package org.arlanto.config;

import org.arlanto.constants.SdkConstants;
import org.springframework.stereotype.Component;

@Component
public class SdkConfiguration {
    private int pollInterval = SdkConstants.DEFAULT_POLL_INTERVAL;
    private int maxRetry = SdkConstants.MAX_RETRY;
    private boolean enableHeadlessBrowser = false;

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
