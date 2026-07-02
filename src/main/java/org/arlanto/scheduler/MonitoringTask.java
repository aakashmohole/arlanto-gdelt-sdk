package org.arlanto.scheduler;

import org.arlanto.client.GdeltClient;
import org.arlanto.logging.LogUtil;
import org.arlanto.model.GdeltRequest;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MonitoringTask implements Runnable{
    private static final Logger logger =
            LogUtil.getLogger(MonitoringTask.class);
    private final GdeltClient gdeltClient;
    private GdeltRequest request;

    public MonitoringTask(
            GdeltClient gdeltClient,
            GdeltRequest request) {

        this.gdeltClient = gdeltClient;
        this.request = request;
    }

    @Override
    public void run() {
        logger.info("Polling started for region: {}", request.getRegion());
        try {
            gdeltClient.fetchEvents(request);
            logger.info("Polling completed successfully.");
        } catch (Exception ex) {
            logger.error("Polling failed.", ex);

        }

    }
}
