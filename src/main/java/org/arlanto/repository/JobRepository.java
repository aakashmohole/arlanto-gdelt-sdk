package org.arlanto.repository;

import org.arlanto.scheduler.RunningJob;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class JobRepository {

    private final Map<String, RunningJob> jobs =
            new ConcurrentHashMap<>();

    public void save(RunningJob runningJob) {

        jobs.put(
                runningJob.getMonitoringJob().getJobId(),
                runningJob
        );
    }

    public Optional<RunningJob> findById(String jobId) {

        return Optional.ofNullable(jobs.get(jobId));
    }

    public void delete(String jobId) {

        jobs.remove(jobId);
    }

    public boolean exists(String jobId) {

        return jobs.containsKey(jobId);
    }

}