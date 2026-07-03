package org.arlanto.test;

import org.arlanto.config.AppConfig;
import org.arlanto.model.GdeltRequest;
import org.arlanto.scheduler.MonitoringTask;
import org.arlanto.scheduler.MonitoringTaskFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class TestMonitoringTask {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        MonitoringTaskFactory factory =
                context.getBean(MonitoringTaskFactory.class);

        GdeltRequest request = new GdeltRequest();

        request.setRegion("India");
        request.setLatitude(19.0760);
        request.setLongitude(72.8777);
        request.setRadius(50);

        MonitoringTask task =
                factory.create(request);

        task.run();

        context.close();
    }
}
