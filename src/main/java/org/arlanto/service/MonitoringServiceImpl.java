package org.arlanto.service;

import org.arlanto.model.GdeltRequest;
import org.arlanto.model.MonitoringJob;
import org.arlanto.model.MonitoringRequest;
import org.arlanto.scheduler.JobManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MonitoringServiceImpl implements MonitoringService {

    private final JobManager jobManager;

    @Autowired
    public MonitoringServiceImpl(JobManager jobManager) {
        this.jobManager = jobManager;
    }

    @Override
    public String startMonitoring(MonitoringRequest request) {
        GdeltRequest gdeltRequest = new GdeltRequest();
        gdeltRequest.setRegion(request.getRegion());
        gdeltRequest.setLatitude(request.getLatitude());
        gdeltRequest.setLongitude(request.getLongitude());
        gdeltRequest.setRadius(request.getRadius());

        MonitoringJob job = jobManager.startJob(gdeltRequest);
        return job.getJobId();
    }

    @Override
    public void stopMonitoring(String jobId) {
        jobManager.stopJob(jobId);
    }
}
