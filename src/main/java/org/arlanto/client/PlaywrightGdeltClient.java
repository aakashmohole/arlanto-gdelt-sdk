package org.arlanto.client;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.arlanto.logging.LogUtil;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

@Component
public class PlaywrightGdeltClient {
    private static final Logger logger = LogUtil.getLogger(PlaywrightGdeltClient.class);

    public String fetchWithBrowser(String url) {
        logger.info("Launching Playwright headless browser to load URL: {}", url);
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();
            page.navigate(url);
            String content = page.locator("body").innerText();
            browser.close();
            logger.info("Successfully fetched content via browser");
            return content;
        } catch (Exception e) {
            logger.error("Failed to fetch with browser", e);
            throw new org.arlanto.exception.GdeltException("Browser fetch failed", e);
        }
    }
}
