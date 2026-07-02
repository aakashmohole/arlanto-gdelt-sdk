package org.arlanto.scheduler;

import org.arlanto.client.GdeltClient;
import org.arlanto.model.GdeltRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MonitoringTaskFactory {
    private final GdeltClient gdeltClient;

    @Autowired
    public MonitoringTaskFactory(GdeltClient gdeltClient) {
        this.gdeltClient = gdeltClient;
    }

    public MonitoringTask create(GdeltRequest request) {

        return new MonitoringTask(
                gdeltClient,
                request
        );

    }
}
