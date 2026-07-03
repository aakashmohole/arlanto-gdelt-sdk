package org.arlanto.scheduler;

import org.arlanto.client.GdeltClient;
import org.arlanto.model.GdeltRequest;
import org.arlanto.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MonitoringTaskFactory {
    private final GdeltClient gdeltClient;
    private final EventService eventService;

    @Autowired
    public MonitoringTaskFactory(GdeltClient gdeltClient, EventService eventService) {
        this.gdeltClient = gdeltClient;
        this.eventService = eventService;
    }

    public MonitoringTask create(GdeltRequest request) {

        return new MonitoringTask(
                gdeltClient,
                eventService,
                request
        );

    }
}
