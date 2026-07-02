package org.arlanto.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

@Component
public class PollingScheduler {
    private final SchedulerFactory schedulerFactory;

    @Autowired
    public PollingScheduler(SchedulerFactory schedulerFactory){
        this.schedulerFactory = schedulerFactory;
    }

    public ScheduledFuture<?> schedule(
            Runnable task,
            long intervalSeconds) {

        return schedulerFactory
                .getScheduler()
                .scheduleWithFixedDelay(
                        task,
                        0,
                        intervalSeconds,
                        TimeUnit.SECONDS
                );
    }
    //This is the class that will repeatedly execute our monitoring task.
}
