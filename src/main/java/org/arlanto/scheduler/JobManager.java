package org.arlanto.scheduler;

import org.arlanto.client.GdeltClient;
import org.arlanto.model.GdeltRequest;
import org.arlanto.model.JobStatus;
import org.arlanto.model.MonitoringJob;
import org.arlanto.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;

@Component
public class JobManager {

    private final JobRepository jobRepository;
    private final PollingScheduler pollingScheduler;
    private final MonitoringTaskFactory taskFactory;

    @Autowired
    public JobManager(
            JobRepository jobRepository,
            PollingScheduler pollingScheduler,
            MonitoringTaskFactory taskFactory) {

        this.jobRepository = jobRepository;
        this.pollingScheduler = pollingScheduler;
        this.taskFactory = taskFactory;
    }

    public MonitoringJob startJob(GdeltRequest request) {
        String jobId = UUID.randomUUID().toString();

        MonitoringTask task =
                taskFactory.create(request);

        ScheduledFuture<?> future =
                pollingScheduler.schedule(task, 120);
        MonitoringJob job = new MonitoringJob();
        job.setJobId(jobId);
        job.setStatus(JobStatus.RUNNING);
        job.setCreatedAt(LocalDateTime.now());
        RunningJob runningJob = new RunningJob(
                job,
                task,
                future
        );
        jobRepository.save(runningJob);
        return job;
    }

    public void stopJob(String jobId) {
        RunningJob runningJob = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found."));
        runningJob.getScheduledFuture().cancel(true);
        runningJob.getMonitoringJob().setStatus(JobStatus.STOPPED);
        jobRepository.save(runningJob);
    }

    public MonitoringJob getJob(String jobId) {
        RunningJob runningJob = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found."));
        return runningJob.getMonitoringJob();
    }

    public boolean isJobRunning(String jobId) {
        return jobRepository.exists(jobId);
    }

}