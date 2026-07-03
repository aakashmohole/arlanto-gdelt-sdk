package org.arlanto.scheduler;

import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Component
public class SchedulerFactory {

    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(5);

    public ScheduledExecutorService getScheduler() {
        return scheduler;
    }

    @PreDestroy
    public void cleanUp() {
        scheduler.shutdown();
    }
}
