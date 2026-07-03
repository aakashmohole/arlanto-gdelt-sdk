package org.arlanto.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.arlanto.entity.JobEntity;
import org.arlanto.model.MonitoringJob;
import org.arlanto.model.MonitoringRequest;
import org.arlanto.scheduler.RunningJob;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Transactional
public class JobRepository {

    @PersistenceContext
    private EntityManager entityManager;

    private final Map<String, RunningJob> activeJobs = new ConcurrentHashMap<>();

    public void save(RunningJob runningJob) {
        activeJobs.put(
                runningJob.getMonitoringJob().getJobId(),
                runningJob
        );

        MonitoringJob job = runningJob.getMonitoringJob();
        JobEntity entity = entityManager.find(JobEntity.class, job.getJobId());
        if (entity == null) {
            entity = new JobEntity();
            entity.setJobId(job.getJobId());
            entity.setCreatedAt(job.getCreatedAt());
        }
        entity.setStatus(job.getStatus());
        if (job.getRequest() != null) {
            entity.setRegion(job.getRequest().getRegion());
            entity.setLatitude(job.getRequest().getLatitude());
            entity.setLongitude(job.getRequest().getLongitude());
            entity.setRadius(job.getRequest().getRadius());
        }

        if (entityManager.find(JobEntity.class, entity.getJobId()) == null) {
            entityManager.persist(entity);
        } else {
            entityManager.merge(entity);
        }
    }

    public Optional<RunningJob> findById(String jobId) {
        RunningJob runningJob = activeJobs.get(jobId);
        if (runningJob != null) {
            return Optional.of(runningJob);
        }

        JobEntity entity = entityManager.find(JobEntity.class, jobId);
        if (entity != null) {
            MonitoringJob job = new MonitoringJob();
            job.setJobId(entity.getJobId());
            job.setStatus(entity.getStatus());
            job.setCreatedAt(entity.getCreatedAt());
            MonitoringRequest request = new MonitoringRequest();
            request.setRegion(entity.getRegion());
            request.setLatitude(entity.getLatitude());
            request.setLongitude(entity.getLongitude());
            request.setRadius(entity.getRadius());
            job.setRequest(request);
            return Optional.of(new RunningJob(job, null, null));
        }

        return Optional.empty();
    }

    public void delete(String jobId) {
        activeJobs.remove(jobId);
        JobEntity entity = entityManager.find(JobEntity.class, jobId);
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    public boolean exists(String jobId) {
        return activeJobs.containsKey(jobId) || entityManager.find(JobEntity.class, jobId) != null;
    }
}