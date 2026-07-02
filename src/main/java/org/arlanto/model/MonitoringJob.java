package org.arlanto.model;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledFuture;

public class MonitoringJob {
    private String jobId;
    private MonitoringRequest request;
    private JobStatus status;
    private LocalDateTime createdAt;

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public MonitoringRequest getRequest() {
        return request;
    }

    public void setRequest(MonitoringRequest request) {
        this.request = request;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
