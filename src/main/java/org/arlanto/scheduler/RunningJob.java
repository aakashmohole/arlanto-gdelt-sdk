package org.arlanto.scheduler;

import org.arlanto.model.MonitoringJob;

import java.util.concurrent.ScheduledFuture;

public class RunningJob {
    private final MonitoringJob monitoringJob;

    private final MonitoringTask monitoringTask;

    private final ScheduledFuture<?> scheduledFuture;

    public RunningJob(
            MonitoringJob monitoringJob,
            MonitoringTask monitoringTask,
            ScheduledFuture<?> scheduledFuture) {

        this.monitoringJob = monitoringJob;
        this.monitoringTask = monitoringTask;
        this.scheduledFuture = scheduledFuture;
    }

    public MonitoringJob getMonitoringJob() {
        return monitoringJob;
    }

    public MonitoringTask getMonitoringTask() {
        return monitoringTask;
    }

    public ScheduledFuture<?> getScheduledFuture() {
        return scheduledFuture;
    }

}
