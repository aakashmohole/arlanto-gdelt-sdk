package org.arlanto.scheduler;

import org.arlanto.client.GdeltClient;
import org.arlanto.logging.LogUtil;
import org.arlanto.model.Event;
import org.arlanto.model.GdeltRequest;
import org.arlanto.model.GdeltResponse;
import org.arlanto.service.EventService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

public class MonitoringTask implements Runnable{
    private static final Logger logger =
            LogUtil.getLogger(MonitoringTask.class);

    private final GdeltClient gdeltClient;
    private final EventService eventService;
    private GdeltRequest request;

    public MonitoringTask(
            GdeltClient gdeltClient,
            EventService eventService,
            GdeltRequest request) {

        this.gdeltClient = gdeltClient;
        this.eventService = eventService;
        this.request = request;
    }

    @Override
    public void run() {

        logger.info("Polling GDELT...");

        try {
            GdeltResponse response =
                    gdeltClient.fetchEvents(request);
            for (Event event : response.getEvents()) {
                eventService.save(event);
            }
            logger.info("Polling completed.");

        } catch (Exception ex) {
            logger.error("Polling failed.", ex);
        }

    }
}
